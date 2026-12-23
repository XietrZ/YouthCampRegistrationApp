package com.youthcamp.registration.ui;

import com.youthcamp.registration.model.ThemeMode;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.DialogPane;

import java.net.URL;
import java.util.Objects;

public final class ThemeManager {

    private static ThemeMode current = ThemeMode.LIGHT;

    private ThemeManager() {
    }

    public static ThemeMode current() {
        return current;
    }

    public static void apply(Scene scene, ThemeMode themeMode) {
        current = themeMode == null ? ThemeMode.LIGHT : themeMode;
        if (scene == null) {
            return;
        }
        scene.getStylesheets().setAll(stylesheet("/css/app.css"), stylesheet("/css/" + current.stylesheetName()));
        applyRootClasses(scene.getRoot());
    }

    public static void apply(DialogPane dialogPane) {
        if (dialogPane == null) {
            return;
        }
        dialogPane.getStylesheets().setAll(stylesheet("/css/app.css"), stylesheet("/css/" + current.stylesheetName()));
        applyRootClasses(dialogPane);
        if (dialogPane.getScene() != null) {
            dialogPane.getScene().getStylesheets().setAll(dialogPane.getStylesheets());
            applyRootClasses(dialogPane.getScene().getRoot());
        }
    }

    private static void applyRootClasses(Parent root) {
        if (root == null) {
            return;
        }
        root.getStyleClass().removeAll("theme-light", "theme-dark");
        root.getStyleClass().add(current.styleClass());
    }

    private static String stylesheet(String path) {
        URL resource = ThemeManager.class.getResource(path);
        return Objects.requireNonNull(resource, "Missing stylesheet " + path).toExternalForm();
    }
}
