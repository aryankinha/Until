#!/usr/bin/env bash
# Boot the "until_test" AVD headless if it is not already running, then wait
# for Android to finish booting.
#
# Usage: scripts/emu-start.sh [--cold]
#   --cold   force a cold boot (ignore quickboot snapshot)
#
# Env overrides:
#   ANDROID_SDK_ROOT   default: ~/Library/Android/sdk
#   AVD_NAME           default: until_test
#   EMU_GPU            default: swiftshader_indirect
#   EMU_PORT           default: 5554
#   BOOT_TIMEOUT       default: 600 (seconds)

set -euo pipefail

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
ADB="$SDK/platform-tools/adb"
EMU="$SDK/emulator/emulator"
AVD_NAME="${AVD_NAME:-until_test}"
EMU_GPU="${EMU_GPU:-swiftshader_indirect}"
EMU_PORT="${EMU_PORT:-5554}"
BOOT_TIMEOUT="${BOOT_TIMEOUT:-600}"

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="$ROOT/artifacts/logs"
mkdir -p "$LOG_DIR"

COLD=0
[ "${1:-}" = "--cold" ] && COLD=1

export ANDROID_SDK_ROOT="$SDK"
export ANDROID_HOME="$SDK"
export JAVA_HOME="${JAVA_HOME:-/Library/Java/JavaVirtualMachines/zulu-17.jdk/Contents/Home}"
export PATH="$SDK/platform-tools:$SDK/emulator:$PATH"

die() { echo "ERROR: $*" >&2; exit 1; }

[ -x "$ADB" ] || die "adb not found at $ADB"
[ -x "$EMU" ] || die "emulator not found at $EMU (run sdkmanager 'emulator')"

# Find an already-running emulator whose AVD name matches.
find_running() {
  local serial state name
  while read -r serial state _; do
    case "$serial" in emulator-*) ;; *) continue ;; esac
    [ "$state" = "device" ] || continue
    name="$("$ADB" -s "$serial" emu avd name 2>/dev/null | head -1 | tr -d '\r' || true)"
    if [ "$name" = "$AVD_NAME" ]; then
      echo "$serial"
      return 0
    fi
  done < <("$ADB" devices 2>/dev/null | tail -n +2)
  return 1
}

SERIAL=""
if SERIAL="$(find_running)"; then
  echo "Emulator already running: $SERIAL ($AVD_NAME)"
else
  echo "Starting $AVD_NAME on port $EMU_PORT (gpu=$EMU_GPU, headless)..."
  EMU_ARGS=(
    -avd "$AVD_NAME"
    -port "$EMU_PORT"
    -no-window
    -no-audio
    -no-boot-anim
    -gpu "$EMU_GPU"
    -no-snapshot
    -netdelay none
    -netspeed full
  )
  [ "$COLD" = "1" ] && EMU_ARGS+=(-no-snapshot-load)

  # Detach so the emulator survives this shell.
  nohup "$EMU" "${EMU_ARGS[@]}" >"$LOG_DIR/emulator-$AVD_NAME.out" 2>&1 &
  EMU_PID=$!
  echo "  emulator pid $EMU_PID  log: $LOG_DIR/emulator-$AVD_NAME.out"

  # adb may briefly see the device as offline; wait for a device to appear,
  # but bail out early if the emulator process died instead of hanging.
  deadline=$((SECONDS + 120))
  while [ -z "$SERIAL" ]; do
    if ! kill -0 "$EMU_PID" 2>/dev/null && ! pgrep -f "qemu-system-.*-avd $AVD_NAME" >/dev/null 2>&1; then
      echo "--- last 40 lines of emulator log ---" >&2
      tail -40 "$LOG_DIR/emulator-$AVD_NAME.out" >&2 || true
      die "emulator exited before registering with adb"
    fi
    [ $SECONDS -ge $deadline ] && die "emulator did not register with adb in 120s (see $LOG_DIR/emulator-$AVD_NAME.out)"
    SERIAL="$(find_running || true)"
    [ -z "$SERIAL" ] && sleep 1
  done
fi

echo "Waiting for boot_completed=1 on $SERIAL (timeout ${BOOT_TIMEOUT}s)..."
"$ADB" -s "$SERIAL" wait-for-device

deadline=$((SECONDS + BOOT_TIMEOUT))
boot=""
while :; do
  boot="$("$ADB" -s "$SERIAL" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  [ "$boot" = "1" ] && break
  if [ $SECONDS -ge $deadline ]; then
    echo "--- last 40 lines of emulator log ---" >&2
    tail -40 "$LOG_DIR/emulator-$AVD_NAME.out" >&2 || true
    die "boot did not complete within ${BOOT_TIMEOUT}s"
  fi
  sleep 2
done

# Give PackageManager / SystemUI a moment, then settle the UI.
for _ in $(seq 1 60); do
  "$ADB" -s "$SERIAL" shell service check package >/dev/null 2>&1 && break
  sleep 1
done

"$ADB" -s "$SERIAL" shell wm dismiss-keyguard >/dev/null 2>&1 || true
"$ADB" -s "$SERIAL" shell input keyevent 82 >/dev/null 2>&1 || true
# Deterministic screenshots / UI tests.
for s in window_animation_scale transition_animation_scale animator_duration_scale; do
  "$ADB" -s "$SERIAL" shell settings put global "$s" 0 >/dev/null 2>&1 || true
done
"$ADB" -s "$SERIAL" shell settings put system screen_off_timeout 2147483647 >/dev/null 2>&1 || true
"$ADB" -s "$SERIAL" shell svc power stayon true >/dev/null 2>&1 || true

echo "Booted: $SERIAL"
"$ADB" -s "$SERIAL" shell getprop ro.build.version.release | tr -d '\r' | sed 's/^/  Android /'
"$ADB" -s "$SERIAL" shell getprop ro.build.version.sdk | tr -d '\r' | sed 's/^/  API /'
"$ADB" -s "$SERIAL" shell wm size | tr -d '\r' | sed 's/^/  /'
"$ADB" -s "$SERIAL" shell wm density | tr -d '\r' | sed 's/^/  /'
echo "  serial: $SERIAL"
