package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.model.TeamSummary;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.TeamRepository;
import com.youthcamp.registration.validation.ParticipantValidator;
import com.youthcamp.registration.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamAssignmentServiceTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private ParticipantService participantService;
    private TeamAssignmentService teamAssignmentService;
    private TeamRepository teamRepository;
    private ParticipantRepository participantRepository;

    @BeforeEach
    void setUp() {
        AppPaths paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        databaseManager = new DatabaseManager(paths);
        databaseManager.initialize();
        participantRepository = new ParticipantRepository(databaseManager);
        teamRepository = new TeamRepository(databaseManager);
        teamAssignmentService = new TeamAssignmentService(databaseManager, participantRepository, teamRepository);
        participantService = new ParticipantService(
                databaseManager,
                participantRepository,
                new ParticipantValidator(),
                teamAssignmentService
        );
    }

    @Test
    void seedsTwelveNamedTeams() {
        List<Team> teams = teamRepository.findAll();
        assertEquals(12, teams.size());
        for (int i = 1; i <= 12; i++) {
            assertEquals(i, teams.get(i - 1).teamNumber());
            assertEquals("Team " + i, teams.get(i - 1).name());
        }
    }

    @Test
    void mixedRosterAssignsEveryParticipantAndKeepsFairCounts() {
        registerMixedRoster(24);

        List<Participant> participants = participantService.findAll();
        assertEquals(24, participants.size());
        assertTrue(participants.stream().allMatch(participant -> participant.teamId() != null));

        List<TeamSummary> summaries = teamAssignmentService.summaries();
        assertSpreadAtMostOne(summaries, TeamSummary::memberCount);
        assertSpreadAtMostOne(summaries, TeamSummary::basketballYes);
        assertSpreadAtMostOne(summaries, TeamSummary::volleyballYes);
        assertSpreadAtMostOne(summaries, TeamSummary::chessYes);
        assertSpreadAtMostOne(summaries, TeamSummary::maleCount);
        assertSpreadAtMostOne(summaries, TeamSummary::femaleCount);
    }

    @Test
    void assignmentIsDeterministicForTheSameRoster() {
        registerMixedRoster(18);
        Map<Long, Long> first = currentAssignments();
        teamAssignmentService.rebalanceAll();
        assertEquals(first, currentAssignments());
        teamAssignmentService.rebalanceAll();
        assertEquals(first, currentAssignments());
    }

    @Test
    void existingUnassignedParticipantsReceiveTeamsOnStartupAssignment() throws Exception {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO participants (
                         participant_id, full_name, age, sex, contact_number,
                         basketball, volleyball, chess, registration_date, team_id
                     ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NULL)
                     """)) {
            statement.setString(1, "YC-000099");
            statement.setString(2, "Unassigned Camper");
            statement.setInt(3, 14);
            statement.setString(4, "MALE");
            statement.setString(5, "09170000999");
            statement.setInt(6, 1);
            statement.setNull(7, java.sql.Types.INTEGER);
            statement.setInt(8, 1);
            statement.setString(9, "2026-12-23");
            statement.executeUpdate();
        }

        assertEquals(1, participantRepository.countUnassigned());
        teamAssignmentService.rebalanceIfNeeded();
        Participant assigned = participantRepository.findAll().getFirst();
        assertNotNull(assigned.teamId());
        assertEquals(0, participantRepository.countUnassigned());
    }

    @Test
    void deleteRebalancesRemainingParticipants() {
        registerMixedRoster(13);
        Participant toDelete = participantService.findAll().getFirst();
        participantService.delete(toDelete.id());

        List<Participant> remaining = participantService.findAll();
        assertEquals(12, remaining.size());
        assertTrue(remaining.stream().allMatch(participant -> participant.teamId() != null));
        assertSpreadAtMostOne(teamAssignmentService.summaries(), TeamSummary::memberCount);
    }

    @Test
    void renameUpdatesTeamAndParticipantLabels() {
        registerMixedRoster(2);
        Team team = teamRepository.findAll().getFirst();
        Team renamed = teamAssignmentService.rename(team.id(), "  Eagles  ");

        assertEquals("Eagles", renamed.name());
        assertEquals("Eagles", teamRepository.findAll().getFirst().name());
        assertTrue(participantService.findAll().stream()
                .filter(participant -> team.id() == participant.teamId())
                .allMatch(participant -> "Eagles".equals(participant.teamName())));
    }

    @Test
    void renameRejectsBlankDuplicateAndReservedNames() {
        Team first = teamRepository.findAll().get(0);
        Team second = teamRepository.findAll().get(1);

        assertThrows(ValidationException.class, () -> teamAssignmentService.rename(first.id(), "   "));
        assertThrows(ValidationException.class, () -> teamAssignmentService.rename(first.id(), second.name()));
        assertThrows(ValidationException.class, () -> teamAssignmentService.rename(first.id(), "All teams"));
        assertEquals("Team 1", teamRepository.findAll().getFirst().name());
    }

    @Test
    void twelveBasketballPlayersAreSpreadOnePerTeam() {
        for (int i = 1; i <= 12; i++) {
            participantService.register(new ParticipantDraft(
                    "Player " + i, 14, Sex.MALE, "091700000" + String.format("%02d", i), true, null, false));
        }
        assertSpreadAtMostOne(teamAssignmentService.summaries(), TeamSummary::basketballYes);
        assertTrue(teamAssignmentService.summaries().stream().allMatch(summary -> summary.basketballYes() == 1));
    }

    private void registerMixedRoster(int count) {
        for (int i = 1; i <= count; i++) {
            boolean male = i % 2 == 1;
            boolean sportYes = i % 3 != 0;
            boolean chessYes = i % 4 != 0;
            if (male) {
                participantService.register(new ParticipantDraft(
                        "Male " + i, 13, Sex.MALE, "0917111" + String.format("%04d", i), sportYes, null, chessYes));
            } else {
                participantService.register(new ParticipantDraft(
                        "Female " + i, 13, Sex.FEMALE, "0917222" + String.format("%04d", i), null, sportYes, chessYes));
            }
        }
    }

    private Map<Long, Long> currentAssignments() {
        Map<Long, Long> assignments = new HashMap<>();
        for (Participant participant : participantRepository.findAll()) {
            assignments.put(participant.id(), participant.teamId());
        }
        return assignments;
    }

    private static void assertSpreadAtMostOne(List<TeamSummary> summaries, java.util.function.ToIntFunction<TeamSummary> counter) {
        int max = summaries.stream().mapToInt(counter).max().orElse(0);
        int min = summaries.stream().mapToInt(counter).min().orElse(0);
        assertTrue(max - min <= 1, "Expected counts to differ by at most 1, but saw " + min + " to " + max);
    }
}
