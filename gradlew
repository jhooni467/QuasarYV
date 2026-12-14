#!/bin/sh
#
# QuasarYV Gradle launcher.
# Prefer the standard wrapper if its JAR is present. Otherwise use a Gradle
# installation already available on PATH. GitHub Actions installs Gradle 8.9.
#
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

if [ -f "$WRAPPER_JAR" ]; then
    if [ -n "$JAVA_HOME" ]; then
        JAVACMD="$JAVA_HOME/bin/java"
    else
        JAVACMD=java
    fi
    exec "$JAVACMD" -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
fi

if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi

echo "No se encontró gradle-wrapper.jar ni una instalación de Gradle en PATH." >&2
echo "Usa GitHub Actions para generar el APK o instala Gradle 8.9." >&2
exit 1
