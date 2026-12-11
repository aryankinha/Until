#!/usr/bin/env bash
# Stop the AVD started by emu-start.sh (graceful emu kill, then SIGTERM/SIGKILL).
#
# Usage: scripts/emu-stop.sh
# Env:   ANDROID_SDK_ROOT, AVD_NAME (default until_test)

set -uo pipefail

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
ADB="$SDK/platform-tools/adb"
AVD_NAME="${AVD_NAME:-until_test}"
EMU_PORT="${EMU_PORT:-5554}"

running_pids() {
  # The emulator binary execs qemu-system-<arch>[-headless] with "-avd <name>".
  pgrep -f "qemu-system-.*-avd $AVD_NAME" 2>/dev/null || true
}

# Try to find the serial for this AVD.
SERIAL=""
while read -r serial state _; do
  case "$serial" in emulator-*) ;; *) continue ;; esac
  name="$("$ADB" -s "$serial" emu avd name 2>/dev/null | head -1 | tr -d '\r' || true)"
  if [ "$name" = "$AVD_NAME" ]; then SERIAL="$serial"; break; fi
done < <("$ADB" devices 2>/dev/null | tail -n +2)

if [ -n "$SERIAL" ]; then
  echo "Sending 'emu kill' to $SERIAL ($AVD_NAME)..."
  "$ADB" -s "$SERIAL" emu kill >/dev/null 2>&1 || true
else
  echo "No adb device found for $AVD_NAME."
fi

# Wait for the process to exit *and* for adb to stop listing the device
# (adb keeps a stale "device" row for a second or two after qemu exits).
stopped() {
  [ -z "$(running_pids)" ] || return 1
  "$ADB" devices 2>/dev/null | tail -n +2 | awk '{print $1}' | grep -qx "$EMU_SERIAL" && return 1
  return 0
}
EMU_SERIAL="emulator-$EMU_PORT"

for _ in $(seq 1 30); do
  if stopped; then echo "Emulator stopped."; exit 0; fi
  sleep 1
done

pids="$(running_pids)"
if [ -n "$pids" ]; then
  echo "Still running (pids: $pids), sending TERM..."
  kill $pids 2>/dev/null || true
  sleep 5
fi

pids="$(running_pids)"
if [ -n "$pids" ]; then
  echo "Sending KILL (pids: $pids)..."
  kill -9 $pids 2>/dev/null || true
  sleep 1
fi

if stopped; then
  echo "Emulator stopped."
else
  echo "WARNING: emulator still running." >&2
  exit 1
fi
