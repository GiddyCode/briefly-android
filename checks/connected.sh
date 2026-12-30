#!/usr/bin/env bash
set -eu
python3 wire.py &
server=$!
trap 'kill "$server"' EXIT
./gradlew connectedDebugAndroidTest
