package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.model.TeamSummary;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.TeamRepository;
import com.youthcamp.registration.validation.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TeamAssignmentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TeamAssignmentService.class);

    private final DatabaseManager databaseManager;
    private final ParticipantRepository participantRepository;
    private final TeamRepository teamRepository;

    public TeamAssignmentService(
            DatabaseManager databaseManager,
            ParticipantRepository participantRepository,
            TeamRepository teamRepository
    ) {
        this.databaseManager = databaseManager;
        this.participantRepository = participantRepository;
        this.teamRepository = teamRepository;
    }

    public void rebalanceAll() {
        databaseManager.inTransaction(connection -> {
            rebalance(connection);
            return null;
        });
    }

    public void rebalanceIfNeeded() {
        if (participantRepository.countUnassigned() > 0) {
            rebalanceAll();
        }
    }

    public void rebalance(Connection connection) throws SQLException {
        List<Team> teams = teamRepository.findAll(connection);
        List<Participant> participants = participantRepository.findAllById(connection);
        Map<Long, Long> assignments = TeamAssigner.assign(participants, teams);
        participantRepository.updateTeamAssignments(connection, assignments);
        LOGGER.info("Rebalanced {} participants across {} teams", participants.size(), teams.size());
    }

    public List<TeamSummary> summaries() {
        List<TeamSummary> summaries = new ArrayList<>();
        for (Team team : teamRepository.findAll()) {
            List<Participant> members = participantRepository.findByTeamId(team.id());
            summaries.add(new TeamSummary(
                    team,
                    members.size(),
                    count(members, participant -> participant.sex() == Sex.MALE),
                    count(members, participant -> participant.sex() == Sex.FEMALE),
                    count(members, participant -> Boolean.TRUE.equals(participant.basketball())),
                    count(members, participant -> Boolean.TRUE.equals(participant.volleyball())),
                    count(members, participant -> Boolean.TRUE.equals(participant.chess())),
                    members
            ));
        }
        return summaries;
    }

    public List<Team> teams() {
        return teamRepository.findAll();
    }

    public Team rename(long teamId, String name) {
        String normalized = name == null ? "" : name.trim();
        List<String> errors = new ArrayList<>();
        if (normalized.isEmpty()) {
            errors.add("Team name is required.");
        } else if (normalized.length() < AppConstants.MIN_NAME_LENGTH
                || normalized.length() > AppConstants.MAX_NAME_LENGTH) {
            errors.add("Team name must be between " + AppConstants.MIN_NAME_LENGTH
                    + " and " + AppConstants.MAX_NAME_LENGTH + " characters.");
        }
        if ("all teams".equals(normalized.toLowerCase(Locale.ROOT))) {
            errors.add("Team name cannot be All teams.");
        }

        List<Team> teams = teamRepository.findAll();
        Team current = teams.stream()
                .filter(team -> team.id() == teamId)
                .findFirst()
                .orElse(null);
        if (current == null) {
            errors.add("Team was not found.");
        }
        boolean duplicate = teams.stream()
                .anyMatch(team -> team.id() != teamId && team.name().equalsIgnoreCase(normalized));
        if (duplicate) {
            errors.add("Another team already uses that name.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        if (current.name().equals(normalized)) {
            return current;
        }
        teamRepository.updateName(teamId, normalized);
        LOGGER.info("Renamed team {} to {}", current.teamNumber(), normalized);
        return new Team(current.id(), current.teamNumber(), normalized);
    }

    private static int count(List<Participant> members, java.util.function.Predicate<Participant> predicate) {
        int total = 0;
        for (Participant participant : members) {
            if (predicate.test(participant)) {
                total++;
            }
        }
        return total;
    }
}
