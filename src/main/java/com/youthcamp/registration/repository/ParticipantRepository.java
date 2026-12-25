package com.youthcamp.registration.repository;

import com.youthcamp.registration.db.DatabaseManager;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Sex;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ParticipantRepository {

    private static final String SELECT_PARTICIPANTS = """
            SELECT p.*, t.name AS team_name
              FROM participants p
              LEFT JOIN teams t ON t.id = p.team_id
            """;

    private final DatabaseManager databaseManager;

    public ParticipantRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public Participant insert(Participant participant) {
        try (Connection connection = databaseManager.getConnection()) {
            return insert(connection, participant);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save participant.", exception);
        }
    }

    public Participant insert(Connection connection, Participant participant) throws SQLException {
        String sql = """
                INSERT INTO participants (
                    participant_id, full_name, age, sex, contact_number,
                    basketball, volleyball, chess, brought_rice, registration_date
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            bindWritableFields(statement, participant);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(connection, keys.getLong(1)).orElseThrow();
                }
            }
            throw new IllegalStateException("Participant insert did not return a generated id.");
        }
    }

    public Participant update(Participant participant) {
        try (Connection connection = databaseManager.getConnection()) {
            return update(connection, participant);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to update participant.", exception);
        }
    }

    public Participant update(Connection connection, Participant participant) throws SQLException {
        String sql = """
                UPDATE participants
                   SET full_name = ?,
                       age = ?,
                       sex = ?,
                       contact_number = ?,
                       basketball = ?,
                       volleyball = ?,
                       chess = ?,
                       brought_rice = ?,
                       team_id = ?,
                       updated_at = datetime('now', 'localtime')
                 WHERE id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, participant.fullName());
            statement.setInt(2, participant.age());
            statement.setString(3, participant.sex().name());
            statement.setString(4, participant.contactNumber());
            setNullableBoolean(statement, 5, participant.basketball());
            setNullableBoolean(statement, 6, participant.volleyball());
            statement.setInt(7, participant.chess() ? 1 : 0);
            statement.setInt(8, participant.broughtRice() ? 1 : 0);
            if (participant.teamId() == null) {
                statement.setNull(9, Types.INTEGER);
            } else {
                statement.setLong(9, participant.teamId());
            }
            statement.setLong(10, participant.id());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new IllegalArgumentException("Participant was not found.");
            }
            return findById(connection, participant.id()).orElseThrow();
        }
    }

    public void deleteById(long id) {
        try (Connection connection = databaseManager.getConnection()) {
            deleteById(connection, id);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to delete participant.", exception);
        }
    }

    public void deleteById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM participants WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    public Optional<Participant> findById(long id) {
        try (Connection connection = databaseManager.getConnection()) {
            return findById(connection, id);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load participant.", exception);
        }
    }

    public Optional<Participant> findById(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PARTICIPANTS + " WHERE p.id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(map(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    public List<Participant> findAll() {
        return query(SELECT_PARTICIPANTS + " ORDER BY p.registration_date DESC, p.id DESC");
    }

    public List<Participant> findAllById(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PARTICIPANTS + " ORDER BY p.id ASC");
             ResultSet resultSet = statement.executeQuery()) {
            return mapAll(resultSet);
        }
    }

    public List<Participant> search(String query) {
        String sql = SELECT_PARTICIPANTS + """
                 WHERE p.participant_id LIKE ?
                    OR p.full_name LIKE ?
                    OR p.contact_number LIKE ?
                    OR p.sex LIKE ?
                    OR IFNULL(t.name, '') LIKE ?
                 ORDER BY p.full_name COLLATE NOCASE, p.id
                """;
        String pattern = "%" + query.trim() + "%";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            statement.setString(4, pattern);
            statement.setString(5, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAll(resultSet);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to search participants.", exception);
        }
    }

    public List<Participant> findRecent(int limit) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_PARTICIPANTS + " ORDER BY p.id DESC LIMIT ?")) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAll(resultSet);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load recent participants.", exception);
        }
    }

    public List<Participant> findByTeamId(long teamId) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT_PARTICIPANTS + " WHERE p.team_id = ? ORDER BY p.full_name COLLATE NOCASE, p.id")) {
            statement.setLong(1, teamId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapAll(resultSet);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load team members.", exception);
        }
    }

    public int countUnassigned() {
        return count("SELECT COUNT(*) FROM participants WHERE team_id IS NULL");
    }

    public void updateTeamAssignments(Connection connection, java.util.Map<Long, Long> assignments) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE participants SET team_id = ?, updated_at = datetime('now', 'localtime') WHERE id = ?")) {
            for (var entry : assignments.entrySet()) {
                statement.setLong(1, entry.getValue());
                statement.setLong(2, entry.getKey());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public int countAll() {
        return count("SELECT COUNT(*) FROM participants");
    }

    public int nextSequence() {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COALESCE(MAX(id), 0) + 1 FROM participants");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to generate the next participant ID.", exception);
        }
    }

    public int nextSequence(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT COALESCE(MAX(id), 0) + 1 FROM participants");
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1);
        }
    }

    public int countBySex(Sex sex) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM participants WHERE sex = ?")) {
            statement.setString(1, sex.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count participants.", exception);
        }
    }

    public int countSport(String column, boolean value) {
        if (!List.of("basketball", "volleyball", "chess").contains(column)) {
            throw new IllegalArgumentException("Unsupported sport column.");
        }
        String sql = "SELECT COUNT(*) FROM participants WHERE " + column + " = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, value ? 1 : 0);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count sport participation.", exception);
        }
    }

    public int countChessBySex(Sex sex, boolean value) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM participants WHERE sex = ? AND chess = ?")) {
            statement.setString(1, sex.name());
            statement.setInt(2, value ? 1 : 0);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count chess participation.", exception);
        }
    }

    private List<Participant> query(String sql) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapAll(resultSet);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to load participants.", exception);
        }
    }

    private int count(String sql) {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1);
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to count participants.", exception);
        }
    }

    private void bindWritableFields(PreparedStatement statement, Participant participant) throws SQLException {
        statement.setString(1, participant.participantId());
        statement.setString(2, participant.fullName());
        statement.setInt(3, participant.age());
        statement.setString(4, participant.sex().name());
        statement.setString(5, participant.contactNumber());
        setNullableBoolean(statement, 6, participant.basketball());
        setNullableBoolean(statement, 7, participant.volleyball());
        statement.setInt(8, participant.chess() ? 1 : 0);
        statement.setInt(9, participant.broughtRice() ? 1 : 0);
        statement.setString(10, participant.registrationDate().toString());
    }

    private static void setNullableBoolean(PreparedStatement statement, int index, Boolean value) throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value ? 1 : 0);
        }
    }

    private static List<Participant> mapAll(ResultSet resultSet) throws SQLException {
        List<Participant> participants = new ArrayList<>();
        while (resultSet.next()) {
            participants.add(map(resultSet));
        }
        return participants;
    }

    private static Participant map(ResultSet resultSet) throws SQLException {
        long teamId = resultSet.getLong("team_id");
        Long assignedTeamId = resultSet.wasNull() ? null : teamId;
        return new Participant(
                resultSet.getLong("id"),
                resultSet.getString("participant_id"),
                resultSet.getString("full_name"),
                resultSet.getInt("age"),
                Sex.fromDatabase(resultSet.getString("sex")),
                resultSet.getString("contact_number"),
                readNullableBoolean(resultSet, "basketball"),
                readNullableBoolean(resultSet, "volleyball"),
                resultSet.getInt("chess") == 1,
                resultSet.getInt("brought_rice") == 1,
                LocalDate.parse(resultSet.getString("registration_date")),
                assignedTeamId,
                resultSet.getString("team_name")
        );
    }

    private static Boolean readNullableBoolean(ResultSet resultSet, String column) throws SQLException {
        int value = resultSet.getInt(column);
        if (resultSet.wasNull()) {
            return null;
        }
        return value == 1;
    }
}
