@rem Gradle wrapper 启动脚本（精简版）：用项目自带的 gradle-wrapper.jar 启动构建。
@rem 需要 JDK 21，优先用 JAVA_HOME，其次用 PATH 里的 java。
@echo off
setlocal

set APP_HOME=%~dp0
if "%APP_HOME:~-1%"=="\" set APP_HOME=%APP_HOME:~0,-1%

if defined JAVA_HOME (
    set JAVA_EXE=%JAVA_HOME%\bin\java.exe
) else (
    set JAVA_EXE=java.exe
)

"%JAVA_EXE%" %JAVA_OPTS% %GRADLE_OPTS% -classpath "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
