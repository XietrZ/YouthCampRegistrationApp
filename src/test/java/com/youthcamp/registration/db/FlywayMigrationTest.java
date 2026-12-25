package com.youthcamp.registration.db;

import com.youthcamp.registration.config.AppPaths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FlywayMigrationTest {

    @TempDir
    Path tempDir;

    @Test
    void flywayCreatesSchemaOutsideInstallationDirectory() throws Exception {
        AppPaths paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        DatabaseManager databaseManager = new DatabaseManager(paths);
        databaseManager.initialize();

        assertTrue(Files.exists(paths.databaseFile()));
        try (Connection connection = databaseManager.getConnection();
             ResultSet tables = connection.getMetaData().getTables(null, null, "participants", null)) {
            assertTrue(tables.next());
        }
        try (Connection connection = databaseManager.getConnection();
             ResultSet columns = connection.getMetaData().getColumns(null, null, "participants", "brought_rice")) {
            assertTrue(columns.next());
        }
        try (Connection connection = databaseManager.getConnection();
             ResultSet history = connection.createStatement().executeQuery(
                     "SELECT version FROM flyway_schema_history WHERE success = 1")) {
            assertTrue(history.next());
        }
    }
}
