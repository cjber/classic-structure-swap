#!/usr/bin/env bash
# Rebuild docs/screenshots from a fresh flat world with the mod loaded.
# Needs Xvfb. Removes the local run world classic-demo first.
set -euo pipefail
cd "$(dirname "$0")/.."
rm -rf run/saves/classic-demo
CLASSIC_SCREENSHOT=1 xvfb-run -a -s "-screen 0 1920x1080x24" ./gradlew runClient
mkdir -p docs/screenshots
for shot in plains-village desert-village snowy-village desert-pyramid jungle-pyramid mineshaft; do
  mv "run/screenshots/${shot}.png" "docs/screenshots/${shot}.png"
done
