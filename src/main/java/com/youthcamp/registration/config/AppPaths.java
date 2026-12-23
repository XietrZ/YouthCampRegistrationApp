package com.youthcamp.registration.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/**
 * Resolves application data directories outside the installation folder.
 * On Windows this is {@code %LOCALAPPDATA%\YouthCampRegistrationApp\}.
 */
public final class AppPaths {

    private final Path rootDirectory;

    public AppPaths(Path rootDirectory) {
        this.rootDirectory = Objects.requireNonNull(rootDirectory, "rootDirectory");
    }

    public static AppPaths systemDefault() {
        return new AppPaths(resolveRootDirectory(
                System.getProperty("os.name", ""),
                System.getenv("LOCALAPPDATA"),
                System.getProperty("user.home", "")
        ));
    }

    static Path resolveRootDirectory(String osName, String localAppData, String userHome) {
        String normalizedOs = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (normalizedOs.contains("win")) {
            String base = (localAppData == null || localAppData.isBlank())
                    ? Path.of(userHome, "AppData", "Local").toString()
                    : localAppData;
            return Path.of(base, AppConstants.APPLICATION_NAME);
        }
        if (normalizedOs.contains("mac")) {
            return Path.of(userHome, "Library", "Application Support", AppConstants.APPLICATION_NAME);
        }
        String xdgDataHome = System.getenv("XDG_DATA_HOME");
        if (xdgDataHome != null && !xdgDataHome.isBlank()) {
            return Path.of(xdgDataHome, AppConstants.APPLICATION_NAME);
        }
        return Path.of(userHome, ".local", "share", AppConstants.APPLICATION_NAME);
    }

    public Path rootDirectory() {
        return rootDirectory;
    }

    public Path dataDirectory() {
        return rootDirectory.resolve("data");
    }

    public Path databaseFile() {
        return dataDirectory().resolve(AppConstants.DATABASE_FILE_NAME);
    }

    public Path backupDirectory() {
        return rootDirectory.resolve("backups");
    }

    public Path logDirectory() {
        return rootDirectory.resolve("logs");
    }

    public Path exportDirectory() {
        return rootDirectory.resolve("exports");
    }

    public void ensureDirectoriesExist() throws IOException {
        Files.createDirectories(dataDirectory());
        Files.createDirectories(backupDirectory());
        Files.createDirectories(logDirectory());
        Files.createDirectories(exportDirectory());
    }
}
