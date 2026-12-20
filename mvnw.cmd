@echo off
setlocal
set MAVEN_VERSION=3.9.11
set MAVEN_HOME_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MAVEN_HOME=%MAVEN_HOME_DIR%\apache-maven-%MAVEN_VERSION%
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  if not exist "%MAVEN_HOME_DIR%" mkdir "%MAVEN_HOME_DIR%"
  set ARCHIVE=%MAVEN_HOME_DIR%\apache-maven-%MAVEN_VERSION%-bin.zip
  if not exist "%ARCHIVE%" powershell -NoProfile -Command "Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile '%ARCHIVE%'"
  powershell -NoProfile -Command "Expand-Archive -Force '%ARCHIVE%' '%MAVEN_HOME_DIR%'"
)
call "%MAVEN_HOME%\bin\mvn.cmd" %*
