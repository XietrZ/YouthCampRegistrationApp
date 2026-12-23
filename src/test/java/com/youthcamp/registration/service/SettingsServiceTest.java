package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.ThemeMode;
import com.youthcamp.registration.repository.SettingsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsServiceTest {

    @TempDir
    Path tempDir;

    private AppPaths paths;
    private DatabaseManager databaseManager;
    private SettingsService settingsService;
    private BackupService backupService;

    @BeforeEach
    void setUp() {
        paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        databaseManager = new DatabaseManager(paths);
        databaseManager.initialize();
        settingsService = new SettingsService(new SettingsRepository(databaseManager));
        backupService = new BackupService(paths, databaseManager);
    }

    @Test
    void missingThemeDefaultsToLight() throws Exception {
        deleteThemeSetting();
        AppSettings settings = settingsService.load();
        assertEquals(ThemeMode.LIGHT, settings.themeMode());
        assertEquals("Youth Camp Registration", settings.campName());
        assertTrue(settings.confirmDelete());
        assertTrue(settings.autoBackupOnExit());
    }

    @Test
    void unknownThemeFallsBackToLight() throws Exception {
        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO app_settings (setting_key, setting_value)
                    VALUES ('theme_mode', 'NEON')
                    ON CONFLICT(setting_key) DO UPDATE SET setting_value = excluded.setting_value
                    """);
        }
        assertEquals(ThemeMode.LIGHT, settingsService.load().themeMode());
    }

    @Test
    void savedThemePersistsAcrossReload() {
        settingsService.save(new AppSettings("North Ridge Camp", false, true, ThemeMode.DARK));

        SettingsService reloaded = new SettingsService(new SettingsRepository(databaseManager));
        AppSettings settings = reloaded.load();
        assertEquals("North Ridge Camp", settings.campName());
        assertEquals(ThemeMode.DARK, settings.themeMode());
        assertEquals(false, settings.confirmDelete());
        assertTrue(settings.autoBackupOnExit());
    }

    @Test
    void restoredDatabaseWithoutThemeOpensInLightMode() throws Exception {
        deleteThemeSetting();
        var backup = backupService.backup();

        settingsService.save(new AppSettings("North Ridge Camp", true, true, ThemeMode.DARK));
        assertEquals(ThemeMode.DARK, settingsService.load().themeMode());

        backupService.restore(backup);
        SettingsService restored = new SettingsService(new SettingsRepository(databaseManager));
        assertEquals(ThemeMode.LIGHT, restored.load().themeMode());
    }

    private void deleteThemeSetting() throws Exception {
        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("DELETE FROM app_settings WHERE setting_key = 'theme_mode'");
        }
    }
}
