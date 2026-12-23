package com.youthcamp.registration.model;

import java.util.List;

public record TeamSummary(
        Team team,
        int memberCount,
        int maleCount,
        int femaleCount,
        int basketballYes,
        int volleyballYes,
        int chessYes,
        List<Participant> members
) {
}
