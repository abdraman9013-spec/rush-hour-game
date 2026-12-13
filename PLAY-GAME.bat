@echo off
title Corridor Clash
cd /d "%~dp0"

set "JAVA_HOME=C:\Users\X380\.jdks\openjdk-25.0.2"
set "PATH=%JAVA_HOME%\bin;%PATH%"

if not exist "%JAVA_HOME%\bin\java.exe" (
  echo Java not found at %JAVA_HOME%
  pause
  exit /b 1
)

if not exist "%~dp0target\corridor-clash.jar" (
  set "MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT"
  call "%~dp0.tools\apache-maven-3.9.9\bin\mvn.cmd" -q -DskipTests package
)

java -jar "%~dp0target\corridor-clash.jar" levels\default.json
pause >nul