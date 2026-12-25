package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.TeamRepository;
import com.youthcamp.registration.validation.ParticipantValidator;
import com.youthcamp.registration.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantServiceTest {

    @TempDir
    Path tempDir;

    private ParticipantService participantService;
    private DatabaseManager databaseManager;

    @BeforeEach
    void setUp() {
        AppPaths paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        databaseManager = new DatabaseManager(paths);
        databaseManager.initialize();
        ParticipantRepository participantRepository = new ParticipantRepository(databaseManager);
        TeamAssignmentService teamAssignmentService = new TeamAssignmentService(
                databaseManager,
                participantRepository,
                new TeamRepository(databaseManager)
        );
        participantService = new ParticipantService(
                databaseManager,
                participantRepository,
                new ParticipantValidator(),
                teamAssignmentService
        );
    }

    @Test
    void registersMaleParticipantAndStoresVolleyballAsNull() throws Exception {
        Participant saved = participantService.register(
                new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));

        assertEquals("YC-000001", saved.participantId());
        assertEquals(LocalDate.now(), saved.registrationDate());
        assertEquals(Boolean.TRUE, saved.basketball());
        assertNull(saved.volleyball());
        assertEquals(Boolean.FALSE, saved.chess());
        assertEquals(Boolean.FALSE, saved.broughtRice());
        assertNotNull(saved.teamId());
        assertTrue(saved.teamName().startsWith("Team "));

        try (Connection connection = databaseManager.getConnection();
             ResultSet resultSet = connection.createStatement().executeQuery(
                     "SELECT volleyball FROM participants WHERE participant_id = 'YC-000001'")) {
            assertTrue(resultSet.next());
            resultSet.getInt("volleyball");
            assertTrue(resultSet.wasNull());
        }
    }

    @Test
    void registersFemaleParticipantAndStoresBasketballAsNull() {
        Participant saved = participantService.register(
                new ParticipantDraft("Maria Santos", 12, Sex.FEMALE, "09181234567", null, true, true));

        assertEquals("YC-000001", saved.participantId());
        assertNull(saved.basketball());
        assertEquals(Boolean.TRUE, saved.volleyball());
        assertNotNull(saved.teamId());
        assertTrue(saved.teamName().startsWith("Team "));
    }

    @Test
    void serviceLayerRejectsInvalidSportsCombination() {
        assertThrows(ValidationException.class, () -> participantService.register(
                new ParticipantDraft("Maria Santos", 12, Sex.FEMALE, "09181234567", true, true, true)));
    }

    @Test
    void updatesAndDeletesParticipant() {
        Participant saved = participantService.register(
                new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));

        Participant updated = participantService.update(saved.id(),
                new ParticipantDraft("Juan D. Cruz", 16, Sex.MALE, "09170000000", false, null, true));
        assertEquals("Juan D. Cruz", updated.fullName());
        assertEquals(16, updated.age());
        assertEquals(saved.participantId(), updated.participantId());
        assertEquals(saved.registrationDate(), updated.registrationDate());
        assertEquals(saved.teamId(), updated.teamId());

        participantService.delete(saved.id());
        assertTrue(participantService.findAll().isEmpty());
    }

    @Test
    void updateCanMoveParticipantToAnotherTeam() {
        Participant first = participantService.register(
                new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));
        participantService.register(
                new ParticipantDraft("Maria Santos", 12, Sex.FEMALE, "09181234567", null, true, true));
        long targetTeamId = participantService.teams().stream()
                .filter(team -> first.teamId() == null || team.id() != first.teamId())
                .findFirst()
                .orElseThrow()
                .id();

        Participant updated = participantService.update(first.id(), new ParticipantDraft(
                first.fullName(),
                first.age(),
                first.sex(),
                first.contactNumber(),
                first.basketball(),
                first.volleyball(),
                first.chess(),
                first.broughtRice(),
                targetTeamId
        ));

        assertEquals(targetTeamId, updated.teamId());
        assertEquals(targetTeamId, participantService.requireById(first.id()).teamId());
        assertThrows(ValidationException.class, () -> participantService.update(first.id(), new ParticipantDraft(
                first.fullName(),
                first.age(),
                first.sex(),
                first.contactNumber(),
                first.basketball(),
                first.volleyball(),
                first.chess(),
                first.broughtRice(),
                999L
        )));
    }

    @Test
    void storesBroughtRiceYesAndNo() {
        Participant withRice = participantService.register(new ParticipantDraft(
                "Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false, true, null));
        Participant withoutRice = participantService.register(new ParticipantDraft(
                "Maria Santos", 12, Sex.FEMALE, "09181234567", null, true, true, false, null));

        assertEquals(Boolean.TRUE, withRice.broughtRice());
        assertEquals("Yes", withRice.broughtRiceLabel());
        assertEquals(Boolean.FALSE, withoutRice.broughtRice());
        assertEquals("No", withoutRice.broughtRiceLabel());
    }

    @Test
    void searchesByNameAndParticipantId() {
        participantService.register(new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));
        participantService.register(new ParticipantDraft("Maria Santos", 12, Sex.FEMALE, "09181234567", null, true, true));

        assertEquals(1, participantService.search("Maria").size());
        assertEquals(1, participantService.search("YC-000001").size());
        assertEquals(2, participantService.search("").size());
        assertEquals(1, participantService.search(participantService.search("Maria").getFirst().teamName()).size());
        assertNotNull(participantService.findAll().getFirst().participantId());
    }
}
