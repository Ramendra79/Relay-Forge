@echo off
@REM ----------------------------------------------------------------------------
@REM Maven Wrapper launcher for Windows (only-script distribution, no wrapper jar).
@REM
@REM On first use, downloads the Maven distribution named by distributionUrl in
@REM .mvn\wrapper\maven-wrapper.properties into %MAVEN_USER_HOME%\wrapper\dists
@REM (default %USERPROFILE%\.m2), then delegates every invocation to it.
@REM Requires curl.exe and tar.exe, which ship with Windows 10 1803+ and 11.
@REM
@REM Optional environment: JAVA_HOME (JDK 21+), MAVEN_USER_HOME,
@REM MVNW_USERNAME / MVNW_PASSWORD (basic auth for a private mirror).
@REM ----------------------------------------------------------------------------
setlocal EnableExtensions

set "MVNW_BASEDIR=%~dp0"
set "MVNW_PROPS=%MVNW_BASEDIR%.mvn\wrapper\maven-wrapper.properties"
if not exist "%MVNW_PROPS%" (
  echo mvnw: cannot find "%MVNW_PROPS%" 1>&2
  exit /b 1
)

set "DIST_URL="
set "DIST_SHA256="
for /f "usebackq eol=# tokens=1,* delims==" %%A in ("%MVNW_PROPS%") do (
  if /i "%%A"=="distributionUrl" set "DIST_URL=%%B"
  if /i "%%A"=="distributionSha256Sum" set "DIST_SHA256=%%B"
)
if not defined DIST_URL (
  echo mvnw: distributionUrl is missing from "%MVNW_PROPS%" 1>&2
  exit /b 1
)

for %%T in ("%DIST_URL:/=" "%") do set "DIST_ARCHIVE=%%~T"
set "DIST_NAME=%DIST_ARCHIVE:-bin.zip=%"
if not defined MAVEN_USER_HOME set "MAVEN_USER_HOME=%USERPROFILE%\.m2"
set "DIST_DIR=%MAVEN_USER_HOME%\wrapper\dists\%DIST_NAME%"
set "MAVEN_HOME_DIR=%DIST_DIR%\%DIST_NAME%"

if exist "%MAVEN_HOME_DIR%\bin\mvn.cmd" goto run

where curl.exe >nul 2>nul || (
  echo mvnw: curl.exe is required to download Maven 1>&2
  exit /b 1
)
where tar.exe >nul 2>nul || (
  echo mvnw: tar.exe is required to extract Maven 1>&2
  exit /b 1
)

set "TMP_DIR=%TEMP%\mvnw-%RANDOM%%RANDOM%"
mkdir "%TMP_DIR%\extract" || exit /b 1

echo mvnw: downloading %DIST_URL% 1>&2
if defined MVNW_USERNAME (
  curl.exe -fsSL -u "%MVNW_USERNAME%:%MVNW_PASSWORD%" -o "%TMP_DIR%\%DIST_ARCHIVE%" "%DIST_URL%"
) else (
  curl.exe -fsSL -o "%TMP_DIR%\%DIST_ARCHIVE%" "%DIST_URL%"
)
if errorlevel 1 goto fail

if not defined DIST_SHA256 goto extract
set "ACTUAL_SHA256="
for /f "usebackq delims=" %%H in (`powershell -NoProfile -NonInteractive -Command "(Get-FileHash -Algorithm SHA256 -LiteralPath '%TMP_DIR%\%DIST_ARCHIVE%').Hash"`) do set "ACTUAL_SHA256=%%H"
if /i not "%ACTUAL_SHA256%"=="%DIST_SHA256%" (
  echo mvnw: checksum mismatch for %DIST_ARCHIVE% 1>&2
  goto fail
)

:extract
tar.exe -xf "%TMP_DIR%\%DIST_ARCHIVE%" -C "%TMP_DIR%\extract"
if errorlevel 1 goto fail
if not exist "%TMP_DIR%\extract\%DIST_NAME%" (
  echo mvnw: unexpected archive layout in %DIST_ARCHIVE% 1>&2
  goto fail
)
if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
if exist "%MAVEN_HOME_DIR%" rmdir /s /q "%MAVEN_HOME_DIR%"
move "%TMP_DIR%\extract\%DIST_NAME%" "%MAVEN_HOME_DIR%" >nul
if errorlevel 1 goto fail
rmdir /s /q "%TMP_DIR%"

:run
call "%MAVEN_HOME_DIR%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%

:fail
if exist "%TMP_DIR%" rmdir /s /q "%TMP_DIR%"
exit /b 1
