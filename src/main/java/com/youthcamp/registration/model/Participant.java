package com.youthcamp.registration.model;

import java.time.LocalDate;
import java.util.Objects;

public record Participant(
        Long id,
        String participantId,
        String fullName,
        int age,
        Sex sex,
        String contactNumber,
        Boolean basketball,
        Boolean volleyball,
        Boolean chess,
        Boolean broughtRice,
        LocalDate registrationDate,
        Long teamId,
        String teamName
) {
    public Participant {
        Objects.requireNonNull(participantId, "participantId");
        Objects.requireNonNull(fullName, "fullName");
        Objects.requireNonNull(sex, "sex");
        Objects.requireNonNull(contactNumber, "contactNumber");
        Objects.requireNonNull(chess, "chess");
        Objects.requireNonNull(broughtRice, "broughtRice");
        Objects.requireNonNull(registrationDate, "registrationDate");
    }

    public String basketballLabel() {
        return sportLabel(basketball);
    }

    public String volleyballLabel() {
        return sportLabel(volleyball);
    }

    public String chessLabel() {
        return sportLabel(chess);
    }

    public String broughtRiceLabel() {
        return sportLabel(broughtRice);
    }

    public String teamLabel() {
        return teamName == null || teamName.isBlank() ? "—" : teamName;
    }

    private static String sportLabel(Boolean value) {
        if (value == null) {
            return "—";
        }
        return value ? "Yes" : "No";
    }
}
