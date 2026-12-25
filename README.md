# YouthCampRegistrationApp

**Youth Camp Registration** is a standalone Windows desktop application for registering youth camp participants and recording their sports-playing abilities.

## Technology stack

- Java 25 LTS
- JavaFX 25
- Maven
- SQLite
- SQLite JDBC
- Flyway
- JUnit 5
- jpackage

## Maven coordinates

| Item | Value |
| --- | --- |
| Group ID | `com.youthcamp` |
| Artifact ID | `youth-camp-registration-app` |
| Version | `1.0.3` |
| Base package | `com.youthcamp.registration` |
| Application class | `com.youthcamp.registration.YouthCampRegistrationApp` |
| Packaging launcher | `com.youthcamp.registration.Launcher` |

## Features

1. Dashboard
2. Register Participant
3. View Participants
4. Search Participants
5. Filter Participants by team, sport, and show count
6. Edit Participant, including assigned team
7. Delete Participant
8. Sports Participation Statistics
9. Teams
10. Export Participants to CSV
11. Export Participants by Team
12. Database Backup
13. Database Restore
14. Application Settings
15. Light and Dark mode

## Participant fields

1. Participant ID (auto-generated, `YC-000001`)
2. Full Name
3. Age
4. Sex (Male / Female)
5. Contact Number
6. Knows How to Play Basketball (Male only)
7. Knows How to Play Volleyball (Female only)
8. Knows How to Play Chess (Everyone)
9. Brought Rice (Yes / No)
10. Registration Date (automatic)
11. Assigned Team (`Team 1` through `Team 12`)

## Sports rules

- Male participants answer Basketball and Chess. Volleyball is hidden and stored as `NULL`.
- Female participants answer Volleyball and Chess. Basketball is hidden and stored as `NULL`.
- These rules are enforced in both the JavaFX UI and the service layer.

## Team assignment

After registration, delete, and startup, participants are automatically assigned across 12 teams. When editing a participant, the assigned team can be changed and that choice is kept. Team names start as `Team 1` through `Team 12` and can be renamed on the Teams page. Automatic assignment keeps team size and Basketball, Volleyball, and Chess Yes counts as even as possible.

## Data locations

The database stays outside the installation directory so upgrades keep existing records.

| Item | Windows location |
| --- | --- |
| Database | `%LOCALAPPDATA%\YouthCampRegistrationApp\data\youthcamp.db` |
| Backups | `%LOCALAPPDATA%\YouthCampRegistrationApp\backups\` |
| Logs | `%LOCALAPPDATA%\YouthCampRegistrationApp\logs\` |

Flyway applies schema migrations on startup.

## Windows installer

| Item | Value |
| --- | --- |
| Application name | `YouthCampRegistrationApp` |
| Installer filename | `YouthCampRegistrationApp-1.0.3.exe` |
| Installation directory | `C:\Program Files\YouthCampRegistrationApp\` |
| Start Menu shortcut | Youth Camp Registration |
| Desktop shortcut | Youth Camp Registration |
| Window title | Youth Camp Registration |

Build the installer on Windows with JDK 25, Maven 3.9+, and WiX Toolset 3.x. Install steps are in [docs/BUILD.md](docs/BUILD.md).

```bat
scripts\package-windows.bat
```

See [docs/BUILD.md](docs/BUILD.md) and [docs/UPGRADE.md](docs/UPGRADE.md).

## Development

```bash
mvn test
mvn javafx:run
```

If `mvn` is not found, use the project scripts, which load the local JDK 25 and Maven install:

```bash
./scripts/run.sh
```

On Windows:

```bat
scripts\run.bat
```

The packaged JAR is not a standalone fat JAR. Launch it with `scripts/run-app.sh` or `scripts/run-app.bat`, or install the Windows package created by `scripts\package-windows.bat`.
