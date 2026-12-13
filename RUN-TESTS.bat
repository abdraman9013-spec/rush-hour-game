@echo off
title Corridor Clash - tests
cd /d "%~dp0"

set "JAVA_HOME=C:\Users\X380\.jdks\openjdk-25.0.2"
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT"

if not exist "%JAVA_HOME%\bin\java.exe" (
  echo Java not found at %JAVA_HOME%
  pause
  exit /b 1
)

if not exist "%~dp0.tools\apache-maven-3.9.9\bin\mvn.cmd" (
  echo Maven missing in .tools\apache-maven-3.9.9
  pause
  exit /b 1
)

call "%~dp0.tools\apache-maven-3.9.9\bin\mvn.cmd" -q test
if errorlevel 1 (
  echo Tests failed.
  pause
  exit /b 1
)

echo All tests passed.
pause