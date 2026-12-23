# Upgrade YouthCampRegistrationApp

Installing a new YouthCampRegistrationApp version must preserve all existing participant records.

## Why records survive an upgrade

- The application is installed in `C:\Program Files\YouthCampRegistrationApp\`
- The SQLite database is stored in `%LOCALAPPDATA%\YouthCampRegistrationApp\data\youthcamp.db`
- Backups are stored in `%LOCALAPPDATA%\YouthCampRegistrationApp\backups\`
- Logs are stored in `%LOCALAPPDATA%\YouthCampRegistrationApp\logs\`

The installer replaces program files only. It does not delete `%LOCALAPPDATA%\YouthCampRegistrationApp\`.

## Upgrade steps

1. Close Youth Camp Registration.
2. Optional: copy `%LOCALAPPDATA%\YouthCampRegistrationApp\data\youthcamp.db` or use **Settings → Backup Database**.
3. Run the new installer, for example `YouthCampRegistrationApp-1.0.0.exe`.
4. Start **Youth Camp Registration** from the Start Menu or Desktop shortcut.
5. Flyway applies any pending schema migrations automatically.

You can also run:

```bat
scripts\upgrade.bat YouthCampRegistrationApp-1.0.0.exe
```

## Restore after a failed upgrade

1. Open Youth Camp Registration.
2. Go to **Settings**.
3. Choose **Restore Database**.
4. Select a file from `%LOCALAPPDATA%\YouthCampRegistrationApp\backups\`.
