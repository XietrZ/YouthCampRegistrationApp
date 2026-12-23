@echo off
setlocal
cd /d "%~dp0\.."

echo Starting Youth Camp Registration...
mvn javafx:run
endlocal
