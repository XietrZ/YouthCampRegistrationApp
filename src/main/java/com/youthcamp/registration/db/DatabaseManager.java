package com.youthcamp.registration.db;

import com.youthcamp.registration.config.AppPaths;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseManager.class);

    private final AppPaths appPaths;
    private final String jdbcUrl;

    public DatabaseManager(AppPaths appPaths) {
        this.appPaths = appPaths;
        this.jdbcUrl = "jdbc:sqlite:" + appPaths.databaseFile().toAbsolutePath();
    }

    public void initialize() {
        try {
            appPaths.ensureDirectoriesExist();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to create YouthCampRegistrationApp data directories.", exception);
        }
        migrate();
        LOGGER.info("Database ready at {}", appPaths.databaseFile());
    }

    public void migrate() {
        Flyway.configure()
                .dataSource(jdbcUrl, null, null)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }

    public <T> T inTransaction(SqlWork<T> work) {
        try (Connection connection = getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new IllegalStateException("Unable to complete the database transaction.", exception);
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to complete the database transaction.", exception);
        }
    }

    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        }
        return connection;
    }

    public void checkpoint() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA wal_checkpoint(TRUNCATE)");
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to checkpoint the YouthCampRegistrationApp database.", exception);
        }
    }

    public Path databaseFile() {
        return appPaths.databaseFile();
    }

    public String jdbcUrl() {
        return jdbcUrl;
    }

    @FunctionalInterface
    public interface SqlWork<T> {
        T execute(Connection connection) throws Exception;
    }
}
