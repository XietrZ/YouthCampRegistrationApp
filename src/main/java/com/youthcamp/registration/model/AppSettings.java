package com.youthcamp.registration.model;

public record AppSettings(
        String campName,
        boolean confirmDelete,
        boolean autoBackupOnExit,
        ThemeMode themeMode
) {
    public AppSettings {
        themeMode = themeMode == null ? ThemeMode.LIGHT : themeMode;
    }

    public static AppSettings defaults() {
        return new AppSettings("Youth Camp Registration", true, true, ThemeMode.LIGHT);
    }
}
