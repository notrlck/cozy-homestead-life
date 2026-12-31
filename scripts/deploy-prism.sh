#!/usr/bin/env bash
set -euo pipefail

# Builds Cozy Homestead Life and copies the slim JAR into $PRISM_MODS_DIR (if set).
REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$REPO_ROOT"

./gradlew build --console=plain

JAR_PATH="$(find ./build/libs -maxdepth 1 -type f -name 'cozyhomestead-*.jar' ! -name '*-sources.jar' | sort | tail -n 1)"
if [[ -z "${JAR_PATH:-}" ]]; then
  echo "Error: no built cozyhomestead JAR found in ./build/libs" >&2
  exit 1
fi

if [[ -z "${PRISM_MODS_DIR:-}" ]]; then
  echo "Built JAR: ${JAR_PATH}"
  echo ""
  echo "PRISM_MODS_DIR is not set. Export it to your Prism Launcher instance mods directory or copy manually:"
  echo "  export PRISM_MODS_DIR=\"<path-to-prism-instance>/minecraft/mods\""
  echo "  ./scripts/deploy-prism.sh"
  echo "Or copy manually:"
  echo "  cp \"${JAR_PATH}\" \"<path-to-prism-instance>/minecraft/mods/\""
  exit 0
fi

mkdir -p "$PRISM_MODS_DIR"
rm -f "$PRISM_MODS_DIR"/cozyhomestead-*.jar
cp "$JAR_PATH" "$PRISM_MODS_DIR/"
echo "Copied ${JAR_PATH} -> ${PRISM_MODS_DIR}/$(basename "$JAR_PATH")"
