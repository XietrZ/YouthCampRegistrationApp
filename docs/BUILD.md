# Build YouthCampRegistrationApp

## Requirements

Install these tools on the Windows PC that builds the installer. The camp PC that only runs Youth Camp Registration does not need them.

- JDK 25 LTS with `jpackage`
- Maven 3.9+
- WiX Toolset 3.x
- Windows 10/11 x64 to produce `YouthCampRegistrationApp-1.0.3.exe`

Use an administrator account for the installs below.

## Install JDK 25 LTS

`jpackage` is included with the JDK, so install the full JDK.

1. Download a Windows x64 JDK 25 installer. Either of these works:
   - Eclipse Temurin: [https://adoptium.net/temurin/releases/](https://adoptium.net/temurin/releases/). Choose **JDK 25 LTS**, **Windows**, **x64**, **.msi**.
   - Oracle JDK 25: [https://www.oracle.com/java/technologies/downloads/](https://www.oracle.com/java/technologies/downloads/). Choose **Windows**, **x64 Installer**.
2. Run the installer.
3. Keep the default folder, for example:
   - Temurin: `C:\Program Files\Eclipse Adoptium\jdk-25.0.5.1+2-hotspot\`
   - Oracle: `C:\Program Files\Java\jdk-25`
4. If the installer offers **Set JAVA_HOME** or **Add to PATH**, enable those options.
5. Finish the install.

If `JAVA_HOME` was not set automatically:

1. Open Start and search for **Edit the system environment variables**.
2. Click **Environment Variables**.
3. Under **System variables**, click **New**:
   - Name: `JAVA_HOME`
   - Value: the JDK folder, for example `C:\Program Files\Eclipse Adoptium\jdk-25.0.5.1+2-hotspot`
4. Edit **Path**, click **New**, and add `%JAVA_HOME%\bin`.
5. Click **OK** on every dialog.

## Install Maven 3.9+

Maven 3.10.3 is the current release and satisfies the 3.9+ requirement.

1. Download the Windows zip from [https://maven.apache.org/download.cgi](https://maven.apache.org/download.cgi): `apache-maven-3.10.3-bin.zip`.
2. Create `C:\Program Files\Maven`.
3. Extract the zip there so this file exists:

```text
C:\Program Files\Maven\apache-maven-3.10.3\bin\mvn.cmd
```

4. Open **Environment Variables** again.
5. Under **System variables**, click **New**:
   - Name: `MAVEN_HOME`
   - Value: `C:\Program Files\Maven\apache-maven-3.10.3`
6. Edit **Path**, click **New**, and add `%MAVEN_HOME%\bin`.
7. Click **OK** on every dialog.

## Install WiX Toolset 3.x

`jpackage` needs WiX 3 to create the Windows `.exe`. Use **WiX 3.14.1**.

1. Open [https://github.com/wixtoolset/wix3/releases/tag/wix3141rtm](https://github.com/wixtoolset/wix3/releases/tag/wix3141rtm).
2. Download `wix314.exe`.
3. Run the installer and accept the defaults.
4. WiX usually installs to:

```text
C:\Program Files (x86)\WiX Toolset v3.14\
```

5. Add WiX to **Path**:
   - Open **Environment Variables**
   - Edit **Path**
   - Click **New**
   - Add `C:\Program Files (x86)\WiX Toolset v3.14\bin`

## Verify the installs

Close any open Command Prompt windows, then open a **new** Command Prompt and run:

```bat
java -version
javac -version
jpackage --version
mvn -version
candle.exe -?
light.exe -?
```

You should see:

- Java **25**
- Maven **3.9** or newer
- `jpackage` print a version
- `candle.exe` and `light.exe` print WiX help text

If a command is not recognized, the PATH change did not load. Close Command Prompt, open it again, and retry. If it still fails, restart Windows.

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

- `target\YouthCampRegistrationApp-1.0.3.jar`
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
3. Invokes `jpackage` to create `YouthCampRegistrationApp-1.0.3.exe`
4. Installs to `C:\Program Files\YouthCampRegistrationApp\`
5. Creates Start Menu and Desktop shortcuts named **Youth Camp Registration**

The generated database is never written to `C:\Program Files\YouthCampRegistrationApp\`. Participant records live in `%LOCALAPPDATA%\YouthCampRegistrationApp\`.
