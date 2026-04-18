#!/bin/sh
# Gradle start up script for POSIX based systems
GRADLE_APP_NAME="Gradle"
GRADLE_OPTS="${GRADLE_OPTS:-"-Dfile.encoding=UTF-8"}"
exec "$(dirname "$0")/gradle/wrapper/gradlew" "$@"
