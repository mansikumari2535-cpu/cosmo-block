#!/usr/bin/env bash
set -euo pipefail

JDK_DIR="/tmp/cosmo-jdk17"

if [ ! -x "$JDK_DIR/bin/java" ]; then
  mkdir -p "$JDK_DIR"
  curl -fsSL "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse" | tar -xz --strip-components=1 -C "$JDK_DIR"
fi

export JAVA_HOME="$JDK_DIR"
export PATH="$JAVA_HOME/bin:$PATH"

java -version

./gradlew --no-daemon :shared:jsBrowserProductionLibraryDistribution

npm --prefix web run build