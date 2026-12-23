package com.youthcamp.registration;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.SettingsRepository;
import com.youthcamp.registration.repository.TeamRepository;
import com.youthcamp.registration.service.BackupService;
import com.youthcamp.registration.service.ExportService;
import com.youthcamp.registration.service.ParticipantService;
import com.youthcamp.registration.service.SettingsService;
import com.youthcamp.registration.service.StatisticsService;
import com.youthcamp.registration.service.TeamAssignmentService;
import com.youthcamp.registration.validation.ParticipantValidator;

public final class AppContext {

    private final AppPaths appPaths;
    private final DatabaseManager databaseManager;
    private final ParticipantService participantService;
    private final StatisticsService statisticsService;
    private final ExportService exportService;
    private final BackupService backupService;
    private final SettingsService settingsService;
    private final TeamAssignmentService teamAssignmentService;

    public AppContext(AppPaths appPaths) {
        this.appPaths = appPaths;
        this.databaseManager = new DatabaseManager(appPaths);
        this.databaseManager.initialize();
        ParticipantRepository participantRepository = new ParticipantRepository(databaseManager);
        TeamRepository teamRepository = new TeamRepository(databaseManager);
        this.teamAssignmentService = new TeamAssignmentService(databaseManager, participantRepository, teamRepository);
        this.teamAssignmentService.rebalanceIfNeeded();
        this.participantService = new ParticipantService(
                databaseManager,
                participantRepository,
                new ParticipantValidator(),
                teamAssignmentService
        );
        this.statisticsService = new StatisticsService(participantRepository);
        this.exportService = new ExportService();
        this.backupService = new BackupService(appPaths, databaseManager, teamAssignmentService);
        this.settingsService = new SettingsService(new SettingsRepository(databaseManager));
    }

    public AppPaths appPaths() {
        return appPaths;
    }

    public DatabaseManager databaseManager() {
        return databaseManager;
    }

    public ParticipantService participantService() {
        return participantService;
    }

    public StatisticsService statisticsService() {
        return statisticsService;
    }

    public ExportService exportService() {
        return exportService;
    }

    public BackupService backupService() {
        return backupService;
    }

    public SettingsService settingsService() {
        return settingsService;
    }

    public TeamAssignmentService teamAssignmentService() {
        return teamAssignmentService;
    }
}
