@echo off
setlocal
cd /d "%~dp0\.."

echo Building YouthCampRegistrationApp...
where java >nul 2>nul
if errorlevel 1 (
  echo Java 25 LTS is required.
  exit /b 1
)
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven is required.
  exit /b 1
)

if exist "target" (
  attrib -R "target\*" /S /D >nul 2>nul
)

mvn clean test package
if errorlevel 1 (
  echo YouthCampRegistrationApp build failed.
  exit /b 1
)

echo YouthCampRegistrationApp build succeeded.
endlocal
