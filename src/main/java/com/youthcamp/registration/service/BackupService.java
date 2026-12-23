package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class BackupService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BackupService.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final AppPaths appPaths;
    private final DatabaseManager databaseManager;
    private final TeamAssignmentService teamAssignmentService;

    public BackupService(AppPaths appPaths, DatabaseManager databaseManager) {
        this(appPaths, databaseManager, null);
    }

    public BackupService(AppPaths appPaths, DatabaseManager databaseManager, TeamAssignmentService teamAssignmentService) {
        this.appPaths = appPaths;
        this.databaseManager = databaseManager;
        this.teamAssignmentService = teamAssignmentService;
    }

    public Path backup() {
        return backupTo(appPaths.backupDirectory().resolve(defaultBackupFileName()));
    }

    public Path backupTo(Path destination) {
        try {
            Files.createDirectories(destination.getParent());
            databaseManager.checkpoint();
            Files.copy(databaseManager.databaseFile(), destination, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Database backup written to {}", destination);
            return destination;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to back up the YouthCampRegistrationApp database.", exception);
        }
    }

    public void restore(Path backupFile) {
        if (backupFile == null || !Files.isRegularFile(backupFile)) {
            throw new IllegalArgumentException("Select a valid YouthCampRegistrationApp backup file.");
        }
        try {
            databaseManager.checkpoint();
            Files.copy(backupFile, databaseManager.databaseFile(), StandardCopyOption.REPLACE_EXISTING);
            databaseManager.migrate();
            if (teamAssignmentService != null) {
                teamAssignmentService.rebalanceIfNeeded();
            }
            LOGGER.info("Database restored from {}", backupFile);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to restore the YouthCampRegistrationApp database.", exception);
        }
    }

    public List<Path> listBackups() {
        Path backupDirectory = appPaths.backupDirectory();
        if (!Files.isDirectory(backupDirectory)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(backupDirectory)) {
            return stream
                    .filter(path -> path.getFileName().toString().endsWith(".db"))
                    .sorted(Comparator.comparing((Path path) -> path.getFileName().toString()).reversed())
                    .toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to list database backups.", exception);
        }
    }

    public String defaultBackupFileName() {
        return "youthcamp-backup-" + LocalDateTime.now().format(TIMESTAMP) + ".db";
    }
}
