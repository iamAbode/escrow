@ECHO OFF
SETLOCAL

SET BASE_DIR=%~dp0
SET WRAPPER_PROPS=%BASE_DIR%.mvn\wrapper\maven-wrapper.properties

IF NOT EXIST "%WRAPPER_PROPS%" (
  ECHO Missing %WRAPPER_PROPS%
  EXIT /B 1
)

FOR /F "tokens=1,* delims==" %%A IN (%WRAPPER_PROPS%) DO (
  IF "%%A"=="distributionUrl" SET DIST_URL=%%B
)

IF "%DIST_URL%"=="" (
  ECHO distributionUrl not found in wrapper properties
  EXIT /B 1
)

SET MAVEN_USER_HOME=%USERPROFILE%\.m2
SET WRAPPER_DIR=%MAVEN_USER_HOME%\wrapper\dists
FOR %%I IN (%DIST_URL%) DO SET DIST_FILE=%%~nxI
SET DIST_NAME=%DIST_FILE:-bin.zip=%
SET INSTALL_DIR=%WRAPPER_DIR%\%DIST_NAME%
SET MAVEN_HOME=%INSTALL_DIR%\apache-maven-%DIST_NAME:apache-maven-=%

IF NOT EXIST "%MAVEN_HOME%\bin\mvn.cmd" (
  IF NOT EXIST "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
  SET ARCHIVE_PATH=%INSTALL_DIR%\%DIST_FILE%
  powershell -Command "Invoke-WebRequest -Uri '%DIST_URL%' -OutFile '%ARCHIVE_PATH%'"
  powershell -Command "Expand-Archive -Path '%ARCHIVE_PATH%' -DestinationPath '%INSTALL_DIR%' -Force"
)

CALL "%MAVEN_HOME%\bin\mvn.cmd" %*
ENDLOCAL
