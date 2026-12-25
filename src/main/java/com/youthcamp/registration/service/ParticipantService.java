package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.validation.ParticipantValidator;
import com.youthcamp.registration.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ParticipantService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ParticipantService.class);

    private final DatabaseManager databaseManager;
    private final ParticipantRepository participantRepository;
    private final ParticipantValidator validator;
    private final TeamAssignmentService teamAssignmentService;

    public ParticipantService(
            DatabaseManager databaseManager,
            ParticipantRepository participantRepository,
            ParticipantValidator validator,
            TeamAssignmentService teamAssignmentService
    ) {
        this.databaseManager = databaseManager;
        this.participantRepository = participantRepository;
        this.validator = validator;
        this.teamAssignmentService = teamAssignmentService;
    }

    public Participant register(ParticipantDraft draft) {
        validator.validate(draft);
        ParticipantDraft normalized = validator.normalize(draft);
        return databaseManager.inTransaction(connection -> {
            String participantId = nextParticipantId(participantRepository.nextSequence(connection));
            Participant participant = new Participant(
                    null,
                    participantId,
                    normalized.fullName(),
                    normalized.age(),
                    normalized.sex(),
                    normalized.contactNumber(),
                    normalized.basketball(),
                    normalized.volleyball(),
                    normalized.chess(),
                    normalized.broughtRice(),
                    LocalDate.now(),
                    null,
                    null
            );
            Participant saved = participantRepository.insert(connection, participant);
            teamAssignmentService.rebalance(connection);
            Participant assigned = participantRepository.findById(connection, saved.id()).orElseThrow();
            LOGGER.info("Registered participant {} on {}", assigned.participantId(), assigned.teamLabel());
            return assigned;
        });
    }

    public Participant update(long id, ParticipantDraft draft) {
        validator.validate(draft);
        ParticipantDraft normalized = validator.normalize(draft);
        return databaseManager.inTransaction(connection -> {
            Participant existing = participantRepository.findById(connection, id)
                    .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
            Team team = resolveTeam(normalized.teamId() == null ? existing.teamId() : normalized.teamId());
            Participant updated = new Participant(
                    existing.id(),
                    existing.participantId(),
                    normalized.fullName(),
                    normalized.age(),
                    normalized.sex(),
                    normalized.contactNumber(),
                    normalized.basketball(),
                    normalized.volleyball(),
                    normalized.chess(),
                    normalized.broughtRice(),
                    existing.registrationDate(),
                    team == null ? existing.teamId() : team.id(),
                    team == null ? existing.teamName() : team.name()
            );
            participantRepository.update(connection, updated);
            Participant saved = participantRepository.findById(connection, id).orElseThrow();
            LOGGER.info("Updated participant {} on {}", saved.participantId(), saved.teamLabel());
            return saved;
        });
    }

    public void delete(long id) {
        databaseManager.inTransaction(connection -> {
            Participant existing = participantRepository.findById(connection, id)
                    .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
            participantRepository.deleteById(connection, id);
            teamAssignmentService.rebalance(connection);
            LOGGER.info("Deleted participant {}", existing.participantId());
            return null;
        });
    }

    public List<Participant> findAll() {
        return participantRepository.findAll();
    }

    public List<Participant> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return participantRepository.search(query.trim());
    }

    public Participant requireById(long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
    }

    public List<Team> teams() {
        return teamAssignmentService.teams();
    }

    String nextParticipantId() {
        return nextParticipantId(participantRepository.nextSequence());
    }

    private Team resolveTeam(Long teamId) {
        if (teamId == null) {
            return null;
        }
        return teamAssignmentService.teams().stream()
                .filter(team -> team.id() == teamId)
                .findFirst()
                .orElseThrow(() -> new ValidationException(List.of("Selected team was not found.")));
    }

    private static String nextParticipantId(int sequence) {
        return AppConstants.PARTICIPANT_ID_PREFIX + String.format(Locale.ROOT, "%06d", sequence);
    }
}
