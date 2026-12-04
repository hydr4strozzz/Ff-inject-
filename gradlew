#!/bin/sh
if [ -z "$JAVA_HOME" ]; then echo "JAVA_HOME not set"; exit 1; fi
DIR=$(cd "$(dirname "$0")" && pwd)
exec java -classpath "$DIR/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
