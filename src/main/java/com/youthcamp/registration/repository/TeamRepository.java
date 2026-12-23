package com.youthcamp.registration.repository;

import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Team;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TeamRepository {

    private final DatabaseManager databaseManager;

    public TeamRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public List<Team> findAll() {
        try (Connection connection = databaseManager.getConnection()) {
            return findAll(connection);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load teams.", exception);
        }
    }

    public List<Team> findAll(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id, team_number, name FROM teams ORDER BY team_number");
             ResultSet resultSet = statement.executeQuery()) {
            List<Team> teams = new ArrayList<>();
            while (resultSet.next()) {
                teams.add(new Team(
                        resultSet.getLong("id"),
                        resultSet.getInt("team_number"),
                        resultSet.getString("name")
                ));
            }
            return teams;
        }
    }
}
