#!/usr/bin/env bash
set -e
mkdir -p out
javac -d out src/main/java/com/fintrack/*.java
java -cp out com.fintrack.FinTrackApp
