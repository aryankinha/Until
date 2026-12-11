#!/usr/bin/env bash
# Capture a screenshot from the "until_test" emulator into artifacts/.
#
# Usage: scripts/screenshot.sh <name>      -> artifacts/<name>.png
#        scripts/screenshot.sh             -> artifacts/screen-<timestamp>.png
#
# Prints the absolute path plus size/dimensions, and fails if the PNG is
# blank or unreadable.

set -euo pipefail

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/Library/Android/sdk}}"
ADB="$SDK/platform-tools/adb"
AVD_NAME="${AVD_NAME:-until_test}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT_DIR="$ROOT/artifacts"
mkdir -p "$OUT_DIR"

name="${1:-screen-$(date +%Y%m%d-%H%M%S)}"
case "$name" in
  *.png) ;;
  *) name="$name.png" ;;
esac
case "$name" in
  /*) out="$name" ;;
  *)  out="$OUT_DIR/$name" ;;
esac
mkdir -p "$(dirname "$out")"

# Pick the emulator serial (prefer the one running our AVD).
SERIAL=""
while read -r serial state _; do
  case "$serial" in emulator-*) ;; *) continue ;; esac
  aname="$("$ADB" -s "$serial" emu avd name 2>/dev/null | head -1 | tr -d '\r' || true)"
  if [ "$aname" = "$AVD_NAME" ]; then SERIAL="$serial"; break; fi
done < <("$ADB" devices 2>/dev/null | tail -n +2)
[ -n "$SERIAL" ] || { echo "ERROR: no running emulator for AVD '$AVD_NAME' (run scripts/emu-start.sh)" >&2; exit 1; }

# screencap writes to a temp file on-device first to avoid partial frames.
"$ADB" -s "$SERIAL" shell screencap -p /sdcard/.screencap.png
"$ADB" -s "$SERIAL" pull /sdcard/.screencap.png "$out" >/dev/null
"$ADB" -s "$SERIAL" shell rm -f /sdcard/.screencap.png >/dev/null 2>&1 || true

[ -s "$out" ] || { echo "ERROR: screenshot is empty: $out" >&2; exit 1; }

# Validate PNG header.
sig="$(od -An -tx1 -N8 "$out" | tr -d ' \n')"
[ "$sig" = "89504e470d0a1a0a" ] || { echo "ERROR: not a PNG (sig=$sig): $out" >&2; exit 1; }

dims="$(sips -g pixelWidth -g pixelHeight "$out" 2>/dev/null | awk '/pixelWidth/{w=$2}/pixelHeight/{h=$2}END{print w"x"h}')"
bytes="$(stat -f%z "$out")"

# Blankness check. Prefer PIL, then ffmpeg (both decode real pixels), and only
# fall back to a compressed-size heuristic if neither is installed. A blank
# screen has near-zero pixel variance and almost no distinct values.
raw="${TMPDIR:-/tmp}/screenshot-$$.gray"
blank="unknown"
if python3 -c "import PIL" >/dev/null 2>&1; then
  if python3 - "$out" <<'PY'
import sys
from PIL import Image
im = Image.open(sys.argv[1]).convert("L").resize((64, 64))
px = list(im.getdata())
mean = sum(px) / len(px)
var = sum((p - mean) ** 2 for p in px) / len(px)
print(f"  variance={var:.1f} distinct={len(set(px))}")
sys.exit(0 if (var > 40 and len(set(px)) > 3) else 1)
PY
  then blank="no"; else blank="yes"; fi
elif command -v ffmpeg >/dev/null 2>&1 \
     && ffmpeg -v error -y -i "$out" -vf "scale=64:64,format=gray" -f rawvideo -pix_fmt gray "$raw" 2>/dev/null; then
  if python3 - "$raw" <<'PY'
import sys
data = open(sys.argv[1], "rb").read()
if len(data) < 4096:
    sys.exit(1)
px = list(data)
mean = sum(px) / len(px)
var = sum((p - mean) ** 2 for p in px) / len(px)
distinct = len(set(px))
print(f"  variance={var:.1f} distinct={distinct}")
sys.exit(0 if (var > 40 and distinct > 3) else 1)
PY
  then blank="no"; else blank="yes"; fi
  rm -f "$raw"
else
  # Fallback heuristic: a uniform 1080x2400 screen compresses to a tiny PNG.
  if [ "$bytes" -lt 8000 ]; then blank="yes(heuristic)"; else blank="no(heuristic)"; fi
fi

echo "saved: $out"
echo "size:  $dims  ($bytes bytes)"
echo "blank: $blank"
[ "${blank%%(*}" = "yes" ] && exit 1
exit 0
