#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
REPO="$(cd "$ROOT/.." && pwd)"
VERSION="${VERSION:-$(cat "$REPO/VERSION" 2>/dev/null || echo 1.8)}"

"$ROOT/receiver/build.sh"
"$ROOT/remote/build.sh"

OUT="$ROOT/build"
rm -rf "$OUT"
mkdir -p "$OUT"

# Receiver (installed on the TV box) — APK only
cp "$ROOT/receiver/build/ptmy-receiver.apk" "$OUT/PtmyRemoteReceiver-v7a-release-v${VERSION}.apk"
cp "$ROOT/receiver/build/ptmy-receiver.apk" "$OUT/PtmyRemoteReceiver-v8a-release-v${VERSION}.apk"

# Remote controller — Android (v7a / v8a); iOS IPA is built by the iOS job
cp "$ROOT/remote/build/ptmy-remote.apk" "$OUT/PtmyRemote-v7a-release-v${VERSION}.apk"
cp "$ROOT/remote/build/ptmy-remote.apk" "$OUT/PtmyRemote-v8a-release-v${VERSION}.apk"

ls -lah "$OUT"
