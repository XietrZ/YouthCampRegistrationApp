package com.youthcamp.registration.util;

import com.youthcamp.registration.model.Participant;

import java.util.ArrayList;
import java.util.List;

public final class ParticipantListFilter {

    private ParticipantListFilter() {
    }

    public static List<Participant> apply(
            List<Participant> participants,
            String teamName,
            boolean basketballYesOnly,
            boolean volleyballYesOnly,
            boolean chessYesOnly,
            Integer limit
    ) {
        List<Participant> matches = new ArrayList<>();
        for (Participant participant : participants) {
            if (teamName != null && !teamName.isBlank() && !teamName.equals(participant.teamName())) {
                continue;
            }
            if (basketballYesOnly && !Boolean.TRUE.equals(participant.basketball())) {
                continue;
            }
            if (volleyballYesOnly && !Boolean.TRUE.equals(participant.volleyball())) {
                continue;
            }
            if (chessYesOnly && !Boolean.TRUE.equals(participant.chess())) {
                continue;
            }
            matches.add(participant);
        }
        if (limit != null && limit > 0 && matches.size() > limit) {
            return List.copyOf(matches.subList(0, limit));
        }
        return List.copyOf(matches);
    }
}
