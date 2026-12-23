#!/usr/bin/env bash
set -euo pipefail

conventions=$HOME/conventions
git clone --quiet --depth 1 --revision=cdcc71e3c1904ba18f2c9735aad7fb0a466ec415 \
  https://github.com/dev-marzahn/conventions "$conventions"
"$conventions/gradlew" -p "$conventions" publishToMavenLocal
exec "$conventions/gradlew" -p "$PWD" "$@"
