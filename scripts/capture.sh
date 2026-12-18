#!/usr/bin/env bash
# Rebuild docs/screenshots from a normal fixed-seed world with the mod loaded.
# Needs Xvfb. Removes the local run world classic-demo first.
# Set CLASSIC_SHOTS=plains-village,desert-village to capture only those scenes.
set -euo pipefail
cd "$(dirname "$0")/.."
all="plains-village desert-village savanna-village taiga-village snowy-village"
shots="${CLASSIC_SHOTS:+${CLASSIC_SHOTS//,/ }}"
shots="${shots:-$all}"
rm -rf run/saves/classic-demo run/screenshots
CLASSIC_SCREENSHOT=1 xvfb-run -a -n "$((400 + RANDOM % 400))" -s "-screen 0 1920x1080x24" ./gradlew runClient
mkdir -p docs/screenshots
for shot in $shots; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
