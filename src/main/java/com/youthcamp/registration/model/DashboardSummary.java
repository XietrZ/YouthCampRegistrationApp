package com.youthcamp.registration.model;

import java.util.List;

public record DashboardSummary(
        int totalParticipants,
        int maleCount,
        int femaleCount,
        int basketballYes,
        int volleyballYes,
        int chessYes,
        List<Participant> recentRegistrations
) {
}
