# Build YouthCampRegistrationApp

## Requirements

- JDK 25 LTS with `jpackage`
- Maven 3.9+
- Windows 10/11 x64 to produce `YouthCampRegistrationApp-1.0.0.exe`

## Compile and test

```bat
scripts\build.bat
```

Equivalent Maven commands:

```bat
mvn -version
java -version
mvn clean test package
```

`mvn package` writes:

- `target\YouthCampRegistrationApp-1.0.0.jar`
- `target\lib\` runtime dependencies, including JavaFX and SQLite natives

## Run from source

```bat
scripts\run.bat
```

or:

```bat
mvn javafx:run
```

## Create the Windows installer

Run this on Windows:

```bat
scripts\package-windows.bat
```

The script:

1. Builds and tests the Maven project
2. Stages the application JAR and libraries
3. Invokes `jpackage` to create `YouthCampRegistrationApp-1.0.0.exe`
4. Installs to `C:\Program Files\YouthCampRegistrationApp\`
5. Creates Start Menu and Desktop shortcuts named **Youth Camp Registration**

The generated database is never written to `C:\Program Files\YouthCampRegistrationApp\`. Participant records live in `%LOCALAPPDATA%\YouthCampRegistrationApp\`.
