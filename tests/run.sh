#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" app/src/main/java/id/salfanet/pvtk/{Engine,MockGame,PresenceDisplay}.java tests/EngineTest.java tests/PresenceTest.java
java -cp "$out" EngineTest
java -cp "$out" PresenceTest
