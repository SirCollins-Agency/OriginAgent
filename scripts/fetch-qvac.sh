#!/bin/sh
# Fetch QVAC's published Maven tree.
#
# QVAC 0.26.0 is distributed as a GitHub release archive, not through Maven
# Central, and the archive carries ~52 MB of artifacts. Committing it to git
# makes every clone and push pay for binaries, so it is downloaded once into
# third_party/qvac-maven (gitignored) and verified against Tether's published
# SHA-256. Gradle calls this script automatically when the tree is missing.
set -eu

ROOT="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
DEST="$ROOT/third_party/qvac-maven"
MARKER="$DEST/io/tether/qvac-sdk-android-llm/0.26.0/qvac-sdk-android-llm-0.26.0.aar"

if [ -f "$MARKER" ]; then
    exit 0
fi

VERSION="0.26.0"
URL="https://github.com/tetherto/qvac/releases/download/sdk-v${VERSION}/qvac-sdk-android-llm-${VERSION}-maven.zip"
SHA256="9c678b688bcd66968205a129d2d3ac595e7508a4e80ccb214640d3b8c703eca1"

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT INT TERM

echo "Fetching QVAC ${VERSION} Maven tree..." >&2
curl -fL --retry 3 --retry-delay 2 -o "$TMP/qvac.zip" "$URL"

echo "$SHA256  $TMP/qvac.zip" | sha256sum -c - >&2
unzip -q "$TMP/qvac.zip" -d "$TMP/out"

SRC="$TMP/out"
if [ -d "$SRC/maven" ]; then
    SRC="$SRC/maven"
fi

mkdir -p "$DEST"
cp -a "$SRC/." "$DEST/"

if [ ! -f "$MARKER" ]; then
    echo "QVAC archive extracted but $MARKER is missing." >&2
    exit 1
fi

echo "QVAC ${VERSION} ready under third_party/qvac-maven." >&2
