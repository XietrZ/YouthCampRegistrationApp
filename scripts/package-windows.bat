@echo off
setlocal EnableExtensions
cd /d "%~dp0\.."

set "APP_NAME=YouthCampRegistrationApp"
set "APP_VERSION=1.0.2"
set "DISPLAY_NAME=Youth Camp Registration"
set "INSTALLER_NAME=YouthCampRegistrationApp-1.0.2.exe"
set "STAGE_DIR=target\jpackage-input"
set "OUTPUT_DIR=target\installer"
set "ICON_FILE=packaging\YouthCampRegistrationApp.ico"

echo Packaging %APP_NAME% %APP_VERSION%...

where jpackage >nul 2>nul
if errorlevel 1 (
  echo jpackage was not found. Install JDK 25 LTS and ensure it is on PATH.
  exit /b 1
)

if not exist "%ICON_FILE%" (
  echo Application icon was not found: %ICON_FILE%
  exit /b 1
)

call scripts\build.bat
if errorlevel 1 exit /b 1

if exist "%STAGE_DIR%" rmdir /s /q "%STAGE_DIR%"
mkdir "%STAGE_DIR%"
copy /y "target\YouthCampRegistrationApp-%APP_VERSION%.jar" "%STAGE_DIR%\" >nul
copy /y "target\lib\*.jar" "%STAGE_DIR%\" >nul

if exist "%OUTPUT_DIR%" (
  attrib -R "%OUTPUT_DIR%\*" /S /D >nul 2>nul
  rmdir /s /q "%OUTPUT_DIR%"
)
mkdir "%OUTPUT_DIR%"

jpackage ^
  --type exe ^
  --name "%DISPLAY_NAME%" ^
  --app-version "%APP_VERSION%" ^
  --vendor "YouthCampRegistrationApp" ^
  --description "%DISPLAY_NAME%" ^
  --input "%STAGE_DIR%" ^
  --main-jar "YouthCampRegistrationApp-%APP_VERSION%.jar" ^
  --main-class com.youthcamp.registration.Launcher ^
  --dest "%OUTPUT_DIR%" ^
  --install-dir "%APP_NAME%" ^
  --icon "%ICON_FILE%" ^
  --win-dir-chooser ^
  --win-menu ^
  --win-menu-group "%DISPLAY_NAME%" ^
  --win-shortcut ^
  --java-options "-Dfile.encoding=UTF-8" ^
  --java-options "--enable-native-access=ALL-UNNAMED"

if errorlevel 1 (
  echo jpackage failed to create the YouthCampRegistrationApp installer.
  exit /b 1
)

if exist "%OUTPUT_DIR%\%DISPLAY_NAME%-%APP_VERSION%.exe" (
  move /y "%OUTPUT_DIR%\%DISPLAY_NAME%-%APP_VERSION%.exe" "%OUTPUT_DIR%\%INSTALLER_NAME%" >nul
)
if exist "%OUTPUT_DIR%\%APP_NAME%-%APP_VERSION%.exe" (
  if /I not "%APP_NAME%-%APP_VERSION%.exe"=="%INSTALLER_NAME%" (
    move /y "%OUTPUT_DIR%\%APP_NAME%-%APP_VERSION%.exe" "%OUTPUT_DIR%\%INSTALLER_NAME%" >nul
  )
)

echo Installer created: %OUTPUT_DIR%\%INSTALLER_NAME%
echo Installation directory: C:\Program Files\YouthCampRegistrationApp\
echo Start Menu shortcut: Youth Camp Registration
echo Desktop shortcut: Youth Camp Registration
echo Participant data remains in %%LOCALAPPDATA%%\YouthCampRegistrationApp\
endlocal
