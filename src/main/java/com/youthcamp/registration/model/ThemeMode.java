package com.youthcamp.registration.model;

public enum ThemeMode {
    LIGHT("Light"),
    DARK("Dark");

    private final String displayName;

    ThemeMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public String styleClass() {
        return this == DARK ? "theme-dark" : "theme-light";
    }

    public String stylesheetName() {
        return this == DARK ? "theme-dark.css" : "theme-light.css";
    }

    public static ThemeMode fromStorage(String value) {
        if (value == null || value.isBlank()) {
            return LIGHT;
        }
        try {
            return ThemeMode.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            return LIGHT;
        }
    }

    @Override
    public String toString() {
        return displayName;
    }
}
