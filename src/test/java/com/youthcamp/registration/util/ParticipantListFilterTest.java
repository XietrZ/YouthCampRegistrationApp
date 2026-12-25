package com.youthcamp.registration.util;

import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Sex;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParticipantListFilterTest {

    @Test
    void filtersByTeamSportYesAndShowLimit() {
        List<Participant> roster = List.of(
                participant(1, "YC-000001", "Male One", Sex.MALE, true, null, true, "Team 1"),
                participant(2, "YC-000002", "Female Two", Sex.FEMALE, null, true, true, "Team 1"),
                participant(3, "YC-000003", "Male Three", Sex.MALE, false, null, false, "Team 2"),
                participant(4, "YC-000004", "Female Four", Sex.FEMALE, null, false, true, "Team 2")
        );

        assertEquals(2, ParticipantListFilter.apply(roster, "Team 1", false, false, false, null).size());
        assertEquals(1, ParticipantListFilter.apply(roster, null, true, false, false, null).size());
        assertEquals(1, ParticipantListFilter.apply(roster, null, false, true, false, null).size());
        assertEquals(3, ParticipantListFilter.apply(roster, null, false, false, true, null).size());
        assertEquals(2, ParticipantListFilter.apply(roster, null, false, false, false, 2).size());
        assertEquals(4, ParticipantListFilter.apply(roster, null, false, false, false, null).size());
        assertEquals("Male One", ParticipantListFilter.apply(roster, "Team 1", true, false, true, 5).getFirst().fullName());
    }

    private static Participant participant(
            long id,
            String participantId,
            String name,
            Sex sex,
            Boolean basketball,
            Boolean volleyball,
            boolean chess,
            String teamName
    ) {
        return new Participant(
                id,
                participantId,
                name,
                14,
                sex,
                "0917000000" + id,
                basketball,
                volleyball,
                chess,
                false,
                LocalDate.of(2026, 12, 23),
                id,
                teamName
        );
    }
}
