package com.youthcamp.registration.service;

import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.model.TeamSummary;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.repository.TeamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
