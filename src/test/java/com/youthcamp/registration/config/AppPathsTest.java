package com.youthcamp.registration.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppPathsTest {

    @TempDir
    Path tempDir;

    @Test
    void windowsPathsUseLocalAppDataAndYouthCampRegistrationApp() {
        Path root = AppPaths.resolveRootDirectory(
                "Windows 11",
                "C:\\Users\\Camper\\AppData\\Local",
                "C:\\Users\\Camper"
        );
        AppPaths paths = new AppPaths(root);

        assertEquals(Path.of("C:\\Users\\Camper\\AppData\\Local", "YouthCampRegistrationApp"), root);
        assertEquals(root.resolve("data").resolve("youthcamp.db"), paths.databaseFile());
        assertEquals(root.resolve("backups"), paths.backupDirectory());
        assertEquals(root.resolve("logs"), paths.logDirectory());
    }

    @Test
    void ensureDirectoriesCreatesDataBackupAndLogFolders() throws Exception {
        AppPaths paths = new AppPaths(tempDir.resolve("YouthCampRegistrationApp"));
        paths.ensureDirectoriesExist();
        assertTrue(paths.dataDirectory().toFile().isDirectory());
        assertTrue(paths.backupDirectory().toFile().isDirectory());
        assertTrue(paths.logDirectory().toFile().isDirectory());
    }
}
