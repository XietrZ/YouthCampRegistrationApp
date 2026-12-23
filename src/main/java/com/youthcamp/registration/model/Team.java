package com.youthcamp.registration.model;

import java.util.Objects;

public record Team(
        long id,
        int teamNumber,
        String name
) {
    public Team {
        Objects.requireNonNull(name, "name");
    }
}
