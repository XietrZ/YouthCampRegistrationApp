package com.youthcamp.registration.model;

public enum Sex {
    MALE("Male"),
    FEMALE("Female");

    private final String displayName;

    Sex(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static Sex fromDatabase(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Sex is required");
        }
        return Sex.valueOf(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return displayName;
    }
}
