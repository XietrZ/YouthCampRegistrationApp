package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.TeamRepository;
import com.youthcamp.registration.util.CsvWriter;
import com.youthcamp.registration.validation.ParticipantValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackupAndExportTest {

    @TempDir
    Path tempDir;

    private AppPaths paths;
    private DatabaseManager databaseManager;
    private ParticipantService participantService;
    private BackupService backupService;

    @BeforeEach
    void setUp() {
        paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        databaseManager = new DatabaseManager(paths);
        databaseManager.initialize();
        participantService = service(databaseManager);
        backupService = new BackupService(paths, databaseManager);
    }

    @Test
    void backupAndRestorePreserveParticipants() {
        participantService.register(new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));
        Path backup = backupService.backup();
        assertTrue(Files.exists(backup));

        participantService.register(new ParticipantDraft("Maria Santos", 12, Sex.FEMALE, "09181234567", null, true, true));
        assertEquals(2, participantService.findAll().size());

        backupService.restore(backup);
        ParticipantService restored = service(databaseManager);
        assertEquals(1, restored.findAll().size());
        assertEquals("Juan Dela Cruz", restored.findAll().getFirst().fullName());
    }

    @Test
    void csvExportIncludesHeadersAndNullSportsAsBlank() throws Exception {
        participantService.register(new ParticipantDraft("Juan Dela Cruz", 15, Sex.MALE, "09171234567", true, null, false));
        Path csv = tempDir.resolve("participants.csv");
        CsvWriter.writeParticipants(csv, participantService.findAll());
        String content = Files.readString(csv);
        assertTrue(content.startsWith("Participant ID,Full Name,Age,Sex,Contact Number,Basketball,Volleyball,Chess,Brought Rice,Registration Date,Team"));
        assertTrue(content.contains("YC-000001,Juan Dela Cruz,15,Male,09171234567,Yes,,No,No,"));
        assertTrue(content.contains("Team "));
    }

    private static ParticipantService service(DatabaseManager databaseManager) {
        ParticipantRepository participantRepository = new ParticipantRepository(databaseManager);
        TeamAssignmentService assignmentService = new TeamAssignmentService(
                databaseManager,
                participantRepository,
                new TeamRepository(databaseManager)
        );
        return new ParticipantService(databaseManager, participantRepository, new ParticipantValidator(), assignmentService);
    }
}
