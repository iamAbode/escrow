#!/bin/sh
set -e

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_PROPS="$BASE_DIR/.mvn/wrapper/maven-wrapper.properties"
MAVEN_USER_HOME="${MAVEN_USER_HOME:-$HOME/.m2}"
WRAPPER_DIR="$MAVEN_USER_HOME/wrapper/dists"

if [ ! -f "$WRAPPER_PROPS" ]; then
  echo "Missing $WRAPPER_PROPS"
  exit 1
fi

DIST_URL="$(sed -n 's/^distributionUrl=//p' "$WRAPPER_PROPS")"
if [ -z "$DIST_URL" ]; then
  echo "distributionUrl not found in wrapper properties"
  exit 1
fi

DIST_FILE="$(basename "$DIST_URL")"
DIST_NAME="${DIST_FILE%-bin.zip}"
INSTALL_DIR="$WRAPPER_DIR/$DIST_NAME"
MAVEN_HOME="$INSTALL_DIR/apache-maven-${DIST_NAME#apache-maven-}"

if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  mkdir -p "$INSTALL_DIR"
  ARCHIVE_PATH="$INSTALL_DIR/$DIST_FILE"

  echo "Downloading Maven distribution: $DIST_URL"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$DIST_URL" -o "$ARCHIVE_PATH"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$DIST_URL" -O "$ARCHIVE_PATH"
  else
    echo "Neither curl nor wget found"
    exit 1
  fi

  echo "Extracting Maven..."
  unzip -q -o "$ARCHIVE_PATH" -d "$INSTALL_DIR"
fi

exec "$MAVEN_HOME/bin/mvn" "$@"
