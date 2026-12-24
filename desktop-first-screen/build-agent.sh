#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
javac --release 17 -d build/agent agent/FirstScreen.java
echo 'Premain-Class: FirstScreen' >build/manifest
jar --create --file first-screen.jar --manifest build/manifest -C build/agent .
