package com.youthcamp.registration.ui;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.model.Team;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.List;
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

    public static Optional<Team> chooseTeam(Window owner, List<Team> teams) {
        if (teams == null || teams.isEmpty()) {
            return Optional.empty();
        }
        ChoiceDialog<Team> dialog = new ChoiceDialog<>(teams.getFirst(), teams);
        dialog.initOwner(owner);
        dialog.setTitle(AppConstants.DISPLAY_NAME);
        dialog.setHeaderText("Export by team");
        dialog.setContentText("Choose a team to export:");
        DialogPane dialogPane = dialog.getDialogPane();
        applyTeamConverter(dialogPane);
        ThemeManager.apply(dialogPane);
        dialog.setOnShown(event -> {
            applyTeamConverter(dialogPane);
            ThemeManager.apply(dialogPane);
            if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() instanceof Stage stage) {
                AppIcons.apply(stage);
            }
        });
        return dialog.showAndWait();
    }

    private static void applyTeamConverter(DialogPane dialogPane) {
        if (dialogPane.lookup(".combo-box") instanceof ComboBox<?> comboBox) {
            @SuppressWarnings("unchecked")
            ComboBox<Team> teamCombo = (ComboBox<Team>) comboBox;
            teamCombo.setConverter(teamConverter());
        }
    }

    private static StringConverter<Team> teamConverter() {
        return new StringConverter<>() {
            @Override
            public String toString(Team team) {
                return team == null ? "" : team.name();
            }

            @Override
            public Team fromString(String string) {
                return null;
            }
        };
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
        alert.setOnShown(event -> {
            ThemeManager.apply(dialogPane);
            if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() instanceof Stage stage) {
                AppIcons.apply(stage);
            }
        });
        return alert;
    }
}
