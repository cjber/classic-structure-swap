#!/usr/bin/env bash
# Rebuild docs/screenshots from a normal fixed-seed world with the mod loaded.
# Runs the Fabric 1.21.1 capture client muted on its own Xvfb display, never the user's desktop.
# Removes the local run world classic-demo first.
# Set CLASSIC_SHOTS=plains-village,desert-village to capture only those scenes.
set -euo pipefail
cd "$(dirname "$0")/.."
all="plains-village desert-village savanna-village taiga-village snowy-village"
shots="${CLASSIC_SHOTS:+${CLASSIC_SHOTS//,/ }}"
shots="${shots:-$all}"

rm -rf run/saves/classic-demo run/screenshots
mkdir -p run/screenshots run/logs docs/screenshots
# Mute every sound category in the repo-local client profile.
touch run/options.txt
sed -i '/^soundCategory_/d' run/options.txt
for category in master music record weather block hostile neutral player ambient voice; do
  echo "soundCategory_${category}:0.0" >> run/options.txt
done

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

# Xvfb starts from a random display at :400 or above: plain -a races other sessions for :99,
# and -d can hand back the desktop's own display.
setsid env CLASSIC_SCREENSHOT=1 CLASSIC_SHOTS="${shots// /,}" LIBGL_ALWAYS_SOFTWARE=1 \
  SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=null \
  timeout --signal=TERM --kill-after=15s 1500s \
  xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1920x1080x24" nice ./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:runCaptureClient --console=plain \
  > run/capture.log 2>&1 &
pid=$!
if ! wait "$pid"; then
  tail -n 100 run/capture.log >&2
  exit 1
fi
pid=

if grep -q 'Classic Structure Swap screenshots captured' run/capture.log; then
  :
else
  tail -n 100 run/capture.log >&2
  echo "Capture run did not finish" >&2
  exit 1
fi

for shot in $shots; do
  if [ ! -s "run/screenshots/${shot}.png" ]; then
    echo "Missing capture run/screenshots/${shot}.png" >&2
    exit 1
  fi
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
echo "Captured ${shots// /, }"
