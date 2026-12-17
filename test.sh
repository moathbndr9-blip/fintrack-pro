#!/usr/bin/env bash
set -euo pipefail
ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT_DIR"
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/com/fintrack/*.java src/test/java/com/fintrack/*.java
java -ea -cp out com.fintrack.FinTrackSelfTest
