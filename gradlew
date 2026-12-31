#!/bin/sh
# Gradle wrapper 启动脚本（精简版）：用项目自带的 gradle-wrapper.jar 启动构建。
# 需要 JDK 21，优先用 JAVA_HOME，其次用 PATH 里的 java。

APP_HOME=$(cd "$(dirname "$0")" && pwd)

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVA_EXE="$JAVA_HOME/bin/java"
elif command -v java >/dev/null 2>&1; then
    JAVA_EXE=java
else
    echo "找不到 Java，请安装 JDK 21 并设置 JAVA_HOME。" >&2
    exit 1
fi

exec "$JAVA_EXE" $JAVA_OPTS $GRADLE_OPTS \
    -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
    org.gradle.wrapper.GradleWrapperMain "$@"
