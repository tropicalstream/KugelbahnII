#!/bin/bash
# Make a preview from the debug renderer on a single connected X3 Pro.
set -euo pipefail
cd "$(dirname "$0")/.."
dest="${1:-Kugelbahn-II-preview.mp4}"
package=com.rayneo.kugelbahn2
dir=$(mktemp -d)
trap 'rm -rf "$dir"' EXIT
take=spotlight
value="${2:-false}"
if [[ "$value" == expansion ]]; then take=expansion; value=true; fi
target=12902400
vfade=32.7
afade=31.7
if [[ "$value" == tour ]]; then
    take=tour; value=true; target=19968000; vfade=51.1; afade=50.1
fi
if [[ "$value" == arcade ]]; then
    take=arcade; value=true; target=13824000; vfade=35.1; afade=34.1
fi
if [[ "$value" == light ]]; then
    take=light; value=true; target=19584000; vfade=50.1; afade=49.1
fi
adb shell am start -S -W -n "$package/.Studio" --ez "$take" "$value"
for i in {1..225}; do
    bytes=$(adb shell run-as "$package" stat -c %s cache/film.f32 2>/dev/null | tr -d '\r' || true)
    if [[ "$bytes" == "$target" ]]; then break; fi
    sleep 1
done
if [[ "$bytes" != "$target" ]]; then echo "Incomplete take" >&2; exit 1; fi
adb exec-out run-as "$package" cat cache/film.mjpg > "$dir/film.mjpg"
adb exec-out run-as "$package" cat cache/film.f32 > "$dir/film.f32"
ffmpeg -loglevel error -n -f mjpeg -framerate 30 -i "$dir/film.mjpg" \
  -f f32le -ar 48000 -ac 2 -i "$dir/film.f32" \
  -vf "vflip,fade=t=in:d=0.32,fade=t=out:st=${vfade}:d=0.9,format=yuv420p" \
  -af "afade=t=in:d=0.22,afade=t=out:st=${afade}:d=1.9" \
  -c:v libx264 -preset medium -crf 15 -c:a aac -b:a 256k -movflags +faststart "$dest"
adb shell run-as "$package" rm cache/film.f32 cache/film.mjpg
