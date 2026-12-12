#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
src=app/src/main/java/id/salfanet/pvtk
javac -d "$out" $src/{Engine,MockGame,PresenceDisplay,Reading,Capability,GameAction,GameAdapter,Status,StateLog,PresenceTracker,ConnectionManager,MockGameAdapter,AccessibilityGameAdapter,BarReader,RegionMatcher}.java tests/EngineTest.java tests/PresenceTest.java tests/StateTest.java tests/BarReaderTest.java tests/RegionMatcherTest.java
java -cp "$out" EngineTest
java -cp "$out" PresenceTest
java -cp "$out" StateTest
java -cp "$out" BarReaderTest
java -cp "$out" RegionMatcherTest
