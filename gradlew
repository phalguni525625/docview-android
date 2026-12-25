#!/usr/bin/env bash
set -euo pipefail
APP_HOME=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
  sep=';'
else
  sep=':'
fi
CP="$APP_HOME/gradle/wrapper/gradle-wrapper-main-8.10.jar"
CP="${CP}${sep}${APP_HOME}/gradle/wrapper/gradle-wrapper-shared-8.10.jar"
CP="${CP}${sep}${APP_HOME}/gradle/wrapper/gradle-cli-8.10.jar"
CP="${CP}${sep}${APP_HOME}/gradle/wrapper/gradle-core-8.10.jar"
CP="${CP}${sep}${APP_HOME}/gradle/wrapper/gradle-files-8.10.jar"
exec java -cp "$CP" org.gradle.wrapper.GradleWrapperMain "$@"
