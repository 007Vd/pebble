#!/bin/sh
# Small Maven bootstrapper for this project. Downloads Maven on first use.
set -eu
MAVEN_VERSION="3.9.11"
MAVEN_HOME_DIR="${MAVEN_USER_HOME:-$HOME/.m2}/wrapper/dists/apache-maven-${MAVEN_VERSION}"
MAVEN_HOME="$MAVEN_HOME_DIR/apache-maven-${MAVEN_VERSION}"
if [ ! -x "$MAVEN_HOME/bin/mvn" ]; then
  mkdir -p "$MAVEN_HOME_DIR"
  ARCHIVE="$MAVEN_HOME_DIR/apache-maven-${MAVEN_VERSION}-bin.zip"
  if [ ! -f "$ARCHIVE" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip" -o "$ARCHIVE"
    elif command -v wget >/dev/null 2>&1; then
      wget "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/${MAVEN_VERSION}/apache-maven-${MAVEN_VERSION}-bin.zip" -O "$ARCHIVE"
    else
      echo "curl or wget is required to download Maven." >&2
      exit 1
    fi
  fi
  command -v unzip >/dev/null 2>&1 || { echo "unzip is required to install Maven." >&2; exit 1; }
  unzip -q -o "$ARCHIVE" -d "$MAVEN_HOME_DIR"
fi
exec "$MAVEN_HOME/bin/mvn" "$@"
