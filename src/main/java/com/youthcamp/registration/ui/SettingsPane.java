package com.youthcamp.registration.ui;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.ThemeMode;
import com.youthcamp.registration.service.BackupService;
import com.youthcamp.registration.service.SettingsService;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.awt.Desktop;
import java.nio.file.Path;
import java.util.function.Consumer;

public class SettingsPane extends VBox {

    private final SettingsService settingsService;
    private final BackupService backupService;
    private final AppPaths appPaths;
    private final Consumer<ThemeMode> onThemePreview;
    private final Runnable onSettingsSaved;
    private final Runnable onDataRestored;

    private final TextField campNameField = new TextField();
    private final CheckBox confirmDeleteCheck = new CheckBox("Confirm before deleting a participant");
    private final CheckBox autoBackupCheck = new CheckBox("Create a database backup when the application exits");
    private final ToggleGroup themeGroup = new ToggleGroup();
    private final ToggleButton lightThemeButton = themeButton("Light", ThemeMode.LIGHT);
    private final ToggleButton darkThemeButton = themeButton("Dark", ThemeMode.DARK);
    private final ListView<String> backupList = new ListView<>();
    private final Label pathLabel = new Label();
    private boolean syncingTheme;

    public SettingsPane(
            SettingsService settingsService,
            BackupService backupService,
            AppPaths appPaths,
            Consumer<ThemeMode> onThemePreview,
            Runnable onSettingsSaved,
            Runnable onDataRestored
    ) {
        this.settingsService = settingsService;
        this.backupService = backupService;
        this.appPaths = appPaths;
        this.onThemePreview = onThemePreview;
        this.onSettingsSaved = onSettingsSaved;
        this.onDataRestored = onDataRestored;

        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                "Settings",
                "Manage camp details, appearance, backups, and local data locations."
        );

        campNameField.setMaxWidth(Double.MAX_VALUE);
        Button saveButton = new Button("Save Settings");
        saveButton.getStyleClass().add("primary-button");
        saveButton.setOnAction(event -> saveSettings());

        Button backupButton = new Button("Backup Database");
        backupButton.getStyleClass().add("secondary-button");
        backupButton.setOnAction(event -> backupNow());

        Button restoreButton = new Button("Restore Database");
        restoreButton.getStyleClass().add("danger-button");
        restoreButton.setOnAction(event -> restoreFromChooser());

        Button openData = folderButton("Open Data Folder", appPaths.dataDirectory());
        Button openBackups = folderButton("Open Backup Folder", appPaths.backupDirectory());
        Button openLogs = folderButton("Open Log Folder", appPaths.logDirectory());

        pathLabel.getStyleClass().add("path-label");
        pathLabel.setWrapText(true);
        backupList.setPrefHeight(168);
        backupList.setPlaceholder(UiSupport.emptyState("No backups yet", "Create a backup to keep a restore point for this camp database."));

        themeGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (syncingTheme || newToggle == null) {
                if (newToggle == null && oldToggle != null) {
                    oldToggle.setSelected(true);
                }
                return;
            }
            onThemePreview.accept(selectedTheme());
        });

        HBox appearanceToggle = new HBox(lightThemeButton, darkThemeButton);
        appearanceToggle.getStyleClass().add("segmented-toggle");
        appearanceToggle.setMaxWidth(Region.USE_PREF_SIZE);

        VBox page = new VBox(16,
                header,
                settingsCard("Camp profile", "This name appears in the application header.", labeled("Camp name", campNameField)),
                settingsCard("Appearance", "Switch the whole application between Light mode and Dark mode. Save Settings to keep the choice after restart.",
                        labeled("Appearance", appearanceToggle)),
                settingsCard("Preferences", "Choose how Youth Camp Registration behaves during everyday use.",
                        confirmDeleteCheck, autoBackupCheck),
                settingsCard("Data & backups", "Participant records stay in the local application data folder so upgrades keep existing data.",
                        pathLabel,
                        new HBox(10, backupButton, restoreButton),
                        new HBox(10, openData, openBackups, openLogs),
                        sectionLabel("Available backups"),
                        backupList),
                settingsCard("About", null, aboutBox())
        );
        getChildren().addAll(UiSupport.pageScroll(page), saveButton);
        VBox.setVgrow(getChildren().getFirst(), Priority.ALWAYS);
        refresh();
    }

    public void refresh() {
        AppSettings settings = settingsService.load();
        campNameField.setText(settings.campName());
        confirmDeleteCheck.setSelected(settings.confirmDelete());
        autoBackupCheck.setSelected(settings.autoBackupOnExit());
        syncThemeControl(ThemeManager.current());
        pathLabel.setText(appPaths.databaseFile().toAbsolutePath().toString());
        backupList.getItems().setAll(backupService.listBackups().stream()
                .map(path -> path.getFileName().toString())
                .toList());
    }

    public void syncThemeControl(ThemeMode themeMode) {
        syncingTheme = true;
        ThemeMode mode = themeMode == null ? ThemeMode.LIGHT : themeMode;
        if (mode == ThemeMode.DARK) {
            darkThemeButton.setSelected(true);
        } else {
            lightThemeButton.setSelected(true);
        }
        syncingTheme = false;
    }

    private void saveSettings() {
        try {
            settingsService.save(new AppSettings(
                    campNameField.getText(),
                    confirmDeleteCheck.isSelected(),
                    autoBackupCheck.isSelected(),
                    selectedTheme()
            ));
            onSettingsSaved.run();
            Dialogs.info(window(), "Settings saved", "Application settings were updated.");
        } catch (RuntimeException exception) {
            Dialogs.error(window(), "Unable to save settings", exception.getMessage());
        }
    }

    private ThemeMode selectedTheme() {
        return darkThemeButton.isSelected() ? ThemeMode.DARK : ThemeMode.LIGHT;
    }

    private void backupNow() {
        try {
            Path backup = backupService.backup();
            refresh();
            Dialogs.info(window(), "Backup complete", "Database backup saved to:\n" + backup);
        } catch (RuntimeException exception) {
            Dialogs.error(window(), "Backup failed", exception.getMessage());
        }
    }

    private void restoreFromChooser() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Restore YouthCampRegistrationApp Database");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQLite database", "*.db"));
        chooser.setInitialDirectory(appPaths.backupDirectory().toFile());
        var file = chooser.showOpenDialog(window());
        if (file == null) {
            return;
        }
        boolean confirmed = Dialogs.confirm(
                window(),
                "Restore database",
                "Restoring will replace the current participant records with the selected backup. Continue?"
        );
        if (!confirmed) {
            return;
        }
        try {
            backupService.restore(file.toPath());
            onDataRestored.run();
            refresh();
            Dialogs.info(window(), "Restore complete", "Participant records were restored from the selected backup.");
        } catch (RuntimeException exception) {
            Dialogs.error(window(), "Restore failed", exception.getMessage());
        }
    }

    private Button folderButton(String text, Path directory) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        button.setOnAction(event -> openDirectory(directory));
        return button;
    }

    private void openDirectory(Path directory) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(directory.toFile());
            } else {
                Dialogs.info(window(), "Folder location", directory.toAbsolutePath().toString());
            }
        } catch (Exception exception) {
            Dialogs.error(window(), "Unable to open folder", directory.toAbsolutePath().toString());
        }
    }

    private VBox aboutBox() {
        Label about = new Label(AppConstants.APPLICATION_NAME + "  •  Version " + AppConstants.VERSION
                + "\nStandalone desktop application for youth camp participant registration.");
        about.getStyleClass().add("page-subtitle");
        about.setWrapText(true);
        return new VBox(about);
    }

    private ToggleButton themeButton(String text, ThemeMode themeMode) {
        ToggleButton button = new ToggleButton(text);
        button.setToggleGroup(themeGroup);
        button.getStyleClass().add("segmented-button");
        button.setUserData(themeMode);
        return button;
    }

    private static VBox settingsCard(String title, String caption, javafx.scene.Node... children) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        VBox card = new VBox(12, titleLabel);
        if (caption != null) {
            Label captionLabel = new Label(caption);
            captionLabel.getStyleClass().add("helper-line");
            captionLabel.setWrapText(true);
            card.getChildren().add(captionLabel);
        }
        card.getChildren().addAll(children);
        card.getStyleClass().add("settings-card");
        return card;
    }

    private static Label sectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private static VBox labeled(String label, javafx.scene.Node field) {
        Label title = new Label(label);
        title.getStyleClass().add("field-label");
        return new VBox(6, title, field);
    }

    private Window window() {
        return getScene() == null ? null : getScene().getWindow();
    }
}
