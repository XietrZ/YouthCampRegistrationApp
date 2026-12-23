package com.youthcamp.registration.ui;

import com.youthcamp.registration.config.AppConstants;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import java.util.Optional;

public final class Dialogs {

    private Dialogs() {
    }

    public static void info(Window owner, String header, String content) {
        show(owner, Alert.AlertType.INFORMATION, header, content);
    }

    public static void error(Window owner, String header, String content) {
        show(owner, Alert.AlertType.ERROR, header, content);
    }

    public static boolean confirm(Window owner, String header, String content) {
        Alert alert = create(owner, Alert.AlertType.CONFIRMATION, header, content);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void show(Window owner, Alert.AlertType type, String header, String content) {
        create(owner, type, header, content).showAndWait();
    }

    private static Alert create(Window owner, Alert.AlertType type, String header, String content) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(AppConstants.DISPLAY_NAME);
        alert.setHeaderText(header);
        alert.setContentText(content);
        DialogPane dialogPane = alert.getDialogPane();
        ThemeManager.apply(dialogPane);
        alert.setOnShown(event -> ThemeManager.apply(dialogPane));
        return alert;
    }
}
