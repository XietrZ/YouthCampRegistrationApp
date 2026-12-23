package com.youthcamp.registration.service;

import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.ThemeMode;
import com.youthcamp.registration.repository.SettingsRepository;

public class SettingsService {

    private final SettingsRepository settingsRepository;

    public SettingsService(SettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    public AppSettings load() {
        return settingsRepository.load();
    }

    public AppSettings save(AppSettings settings) {
        if (settings.campName() == null || settings.campName().isBlank()) {
            throw new IllegalArgumentException("Camp name is required.");
        }
        ThemeMode themeMode = settings.themeMode() == null ? ThemeMode.LIGHT : settings.themeMode();
        AppSettings normalized = new AppSettings(
                settings.campName().trim(),
                settings.confirmDelete(),
                settings.autoBackupOnExit(),
                themeMode
        );
        settingsRepository.save(normalized);
        return normalized;
    }
}
