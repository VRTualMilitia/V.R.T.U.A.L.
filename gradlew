#!/usr/bin/env sh
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
GRADLE_VERSION=8.7
GRADLE_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}/vrtual-bootstrap/gradle-${GRADLE_VERSION}"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    mkdir -p "$(dirname "$GRADLE_HOME")"
    ZIP_PATH="${GRADLE_HOME}.zip"
    if command -v curl >/dev/null 2>&1; then
        curl -fL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o "$ZIP_PATH"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$ZIP_PATH" "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip"
    else
        echo "Install curl or wget to download Gradle ${GRADLE_VERSION}." >&2
        exit 1
    fi
    command -v unzip >/dev/null 2>&1 || { echo "Install unzip to extract Gradle." >&2; exit 1; }
    unzip -q -o "$ZIP_PATH" -d "$(dirname "$GRADLE_HOME")"
    rm -f "$ZIP_PATH"
fi
exec "$GRADLE_HOME/bin/gradle" -p "$APP_HOME" "$@"
