#!/usr/bin/env bash
set -euo pipefail

echo "gradlew $* at $(git rev-parse HEAD), event $GITHUB_EVENT_NAME, event commit $GITHUB_SHA"
[ "$(git rev-parse HEAD)" = "$GITHUB_SHA" ]
