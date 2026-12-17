#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"
rm -rf build
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes src/main/java/com/fintrack/*.java
jar --create --file build/fintrack-pro.jar --main-class com.fintrack.FinTrackApp -C build/classes .
echo "Built build/fintrack-pro.jar"
