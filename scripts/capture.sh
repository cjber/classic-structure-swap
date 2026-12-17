#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh flat world with the mod loaded.
# Needs Xvfb. Removes the local run world classic-demo first.
# Set CLASSIC_SHOTS=plains-village,mineshaft to capture only those scenes.
set -euo pipefail
cd "$(dirname "$0")/.."
all="plains-village desert-village savanna-village taiga-village snowy-village desert-pyramid jungle-pyramid swamp-hut mineshaft"
shots="${CLASSIC_SHOTS:+${CLASSIC_SHOTS//,/ }}"
shots="${shots:-$all}"
rm -rf run/saves/classic-demo run/screenshots
CLASSIC_SCREENSHOT=1 xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClient
mkdir -p docs/screenshots
for shot in $shots; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
