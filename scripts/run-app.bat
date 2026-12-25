@echo off
setlocal
cd /d "%~dp0\.."

if not exist "target\YouthCampRegistrationApp-1.0.3.jar" (
  echo Build YouthCampRegistrationApp first: mvn clean package
  exit /b 1
)

set "MODULE_PATH=target\lib\javafx-base-25.0.5.1-win.jar;target\lib\javafx-controls-25.0.5.1-win.jar;target\lib\javafx-graphics-25.0.5.1-win.jar;target\lib\javafx-fxml-25.0.5.1-win.jar"
set "CLASSPATH=target\YouthCampRegistrationApp-1.0.3.jar;target\lib\*"

echo Starting Youth Camp Registration...
java --module-path "%MODULE_PATH%" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics,ALL-UNNAMED -classpath "%CLASSPATH%" com.youthcamp.registration.Launcher
endlocal
