package com.youthcamp.registration;

/**
 * Packaging entry point for YouthCampRegistrationApp.
 * JavaFX requires a launcher that does not extend {@link javafx.application.Application}
 * when the application is started from a fat JAR or jpackage image.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        YouthCampRegistrationApp.main(args);
    }
}
