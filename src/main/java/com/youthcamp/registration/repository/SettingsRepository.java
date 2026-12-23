package com.youthcamp.registration.repository;

import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.ThemeMode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsRepository {

    private final DatabaseManager databaseManager;

    public SettingsRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public AppSettings load() {
        AppSettings defaults = AppSettings.defaults();
        return new AppSettings(
                get("camp_name", defaults.campName()),
                Boolean.parseBoolean(get("confirm_delete", Boolean.toString(defaults.confirmDelete()))),
                Boolean.parseBoolean(get("auto_backup_on_exit", Boolean.toString(defaults.autoBackupOnExit()))),
                ThemeMode.fromStorage(get("theme_mode", defaults.themeMode().name()))
        );
    }

    public void save(AppSettings settings) {
        put("camp_name", settings.campName());
        put("confirm_delete", Boolean.toString(settings.confirmDelete()));
        put("auto_backup_on_exit", Boolean.toString(settings.autoBackupOnExit()));
        put("theme_mode", settings.themeMode().name());
    }

    private String get(String key, String fallback) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT setting_value FROM app_settings WHERE setting_key = ?")) {
            statement.setString(1, key);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString(1);
                }
                return fallback;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load application settings.", exception);
        }
    }

    private void put(String key, String value) {
        String sql = """
                INSERT INTO app_settings (setting_key, setting_value)
                VALUES (?, ?)
                ON CONFLICT(setting_key) DO UPDATE SET setting_value = excluded.setting_value
                """;
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, key);
            statement.setString(2, value);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save application settings.", exception);
        }
    }
}
