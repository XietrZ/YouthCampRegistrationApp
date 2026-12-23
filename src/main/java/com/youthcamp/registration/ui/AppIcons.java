package com.youthcamp.registration.ui;

import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.List;

public final class AppIcons {

    private static final List<Image> ICONS = loadIcons();

    private AppIcons() {
    }

    public static void apply(Stage stage) {
        if (stage != null && !ICONS.isEmpty()) {
            stage.getIcons().setAll(ICONS);
        }
    }

    private static List<Image> loadIcons() {
        try (InputStream input = AppIcons.class.getResourceAsStream("/icons/app-icon.png")) {
            if (input == null) {
                return List.of();
            }
            return List.of(new Image(input));
        } catch (Exception exception) {
            return List.of();
        }
    }
}
