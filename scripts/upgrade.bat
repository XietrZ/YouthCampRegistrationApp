@echo off
setlocal
cd /d "%~dp0\.."

echo YouthCampRegistrationApp upgrade
echo Participant records in %%LOCALAPPDATA%%\YouthCampRegistrationApp\ are preserved.

if "%~1"=="" (
  echo Usage: scripts\upgrade.bat YouthCampRegistrationApp-1.0.1.exe
  exit /b 1
)

if not exist "%~1" (
  echo Installer not found: %~1
  exit /b 1
)

echo Close Youth Camp Registration before continuing.
pause

echo Starting installer %~1
start /wait "" "%~1"

echo Upgrade finished. Existing records remain in %%LOCALAPPDATA%%\YouthCampRegistrationApp\data\youthcamp.db
endlocal
