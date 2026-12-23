package com.youthcamp.registration.ui;

import com.youthcamp.registration.AppContext;
import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ThemeMode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainView extends BorderPane {

    private final AppContext appContext;
    private final StackPane content = new StackPane();
    private final DashboardPane dashboardPane;
    private final ParticipantsPane participantsPane;
    private final StatisticsPane statisticsPane;
    private final TeamsPane teamsPane;
    private final SettingsPane settingsPane;
    private final Label headerCampName = new Label();
    private final Label headerPage = new Label();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();

    public MainView(AppContext appContext) {
        this.appContext = appContext;
        getStyleClass().add("root-pane");

        dashboardPane = new DashboardPane(appContext.statisticsService(), appContext.settingsService());
        participantsPane = new ParticipantsPane(
                appContext.participantService(),
                appContext.exportService(),
                appContext.settingsService(),
                appContext.teamAssignmentService(),
                appContext.appPaths(),
                this::openEditor,
                this::refreshAll
        );
        statisticsPane = new StatisticsPane(appContext.statisticsService());
        teamsPane = new TeamsPane(appContext.teamAssignmentService(), this::refreshAll);
        settingsPane = new SettingsPane(
                appContext.settingsService(),
                appContext.backupService(),
                appContext.appPaths(),
                this::previewTheme,
                this::onSettingsSaved,
                this::onDataRestored
        );

        content.getStyleClass().add("content-pane");
        content.setMinSize(0, 0);
        setLeft(sidebar());
        setTop(header());
        setCenter(content);
        showDashboard();
        refreshHeader();
    }

    public void applyTheme(ThemeMode themeMode) {
        if (getScene() != null) {
            ThemeManager.apply(getScene(), themeMode);
        }
        settingsPane.syncThemeControl(themeMode);
    }

    public void backupOnExitIfEnabled() {
        AppSettings settings = appContext.settingsService().load();
        if (settings.autoBackupOnExit()) {
            appContext.backupService().backup();
        }
    }

    private VBox sidebar() {
        Label mark = new Label("YC");
        mark.getStyleClass().add("brand-mark");
        Label brand = new Label(AppConstants.DISPLAY_NAME);
        brand.getStyleClass().add("brand-title");
        brand.setWrapText(true);
        Label version = new Label("Version " + AppConstants.VERSION);
        version.getStyleClass().add("brand-subtitle");
        VBox brandText = new VBox(2, brand, version);
        HBox brandRow = new HBox(12, mark, brandText);
        brandRow.getStyleClass().add("brand-row");
        brandRow.setAlignment(Pos.CENTER_LEFT);

        VBox nav = new VBox(6,
                navButton("Dashboard", this::showDashboard),
                navButton("Register Participant", this::showRegister),
                navButton("View Participants", this::showParticipants),
                navButton("Sports Statistics", this::showStatistics),
                navButton("Teams", this::showTeams),
                navButton("Settings", this::showSettings)
        );
        VBox sidebar = new VBox(22, brandRow, nav);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(24, 16, 24, 16));
        sidebar.setPrefWidth(248);
        sidebar.setMinWidth(248);
        return sidebar;
    }

    private HBox header() {
        headerCampName.getStyleClass().add("header-title");
        headerPage.getStyleClass().add("header-subtitle");
        VBox titles = new VBox(4, headerCampName, headerPage);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(16, titles, spacer);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18, 28, 18, 28));
        return header;
    }

    private Button navButton(String text, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setOnAction(event -> action.run());
        navButtons.put(text, button);
        return button;
    }

    private void showDashboard() {
        dashboardPane.refresh();
        setPage("Dashboard", dashboardPane);
    }

    private void showRegister() {
        ParticipantFormPane form = new ParticipantFormPane(
                appContext.participantService(),
                null,
                saved -> {
                    refreshAll();
                    Dialogs.info(getScene() == null ? null : getScene().getWindow(),
                            "Registration complete",
                            saved.fullName() + " was registered as " + saved.participantId()
                                    + " and assigned to " + saved.teamLabel() + ".");
                },
                this::showDashboard
        );
        setPage("Register Participant", form);
    }

    private void showParticipants() {
        participantsPane.refresh();
        setPage("View Participants", participantsPane);
    }

    private void showStatistics() {
        statisticsPane.refresh();
        setPage("Sports Statistics", statisticsPane);
    }

    private void showTeams() {
        teamsPane.refresh();
        setPage("Teams", teamsPane);
    }

    private void showSettings() {
        settingsPane.refresh();
        setPage("Settings", settingsPane);
    }

    private void openEditor(Participant participant) {
        ParticipantFormPane form = new ParticipantFormPane(
                appContext.participantService(),
                participant,
                saved -> {
                    refreshAll();
                    showParticipants();
                    Dialogs.info(getScene() == null ? null : getScene().getWindow(),
                            "Participant updated",
                            saved.fullName() + " was updated and assigned to \n" + saved.teamLabel() + ".");
                },
                this::showParticipants
        );
        setPage("Edit Participant", form);
        setActiveNav("View Participants");
    }

    private void setPage(String pageTitle, javafx.scene.Node node) {
        headerPage.setText(pageTitle);
        setActiveNav(pageTitle.equals("Edit Participant") ? "View Participants" : pageTitle);
        content.getChildren().setAll(node);
        StackPane.setAlignment(node, Pos.TOP_LEFT);
        if (node instanceof javafx.scene.layout.Region region) {
            region.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            region.setMinSize(0, 0);
            if (!region.prefWidthProperty().isBound()) {
                region.prefWidthProperty().bind(content.widthProperty());
            }
            if (!region.prefHeightProperty().isBound()) {
                region.prefHeightProperty().bind(content.heightProperty());
            }
        }
    }

    private void setActiveNav(String label) {
        navButtons.forEach((text, button) -> {
            button.getStyleClass().remove("nav-button-active");
            if (text.equals(label)) {
                button.getStyleClass().add("nav-button-active");
            }
        });
    }

    private void refreshAll() {
        dashboardPane.refresh();
        participantsPane.refresh();
        statisticsPane.refresh();
        teamsPane.refresh();
        settingsPane.refresh();
        refreshHeader();
    }

    private void refreshHeader() {
        headerCampName.setText(appContext.settingsService().load().campName());
    }

    private void previewTheme(ThemeMode themeMode) {
        applyTheme(themeMode);
    }

    private void onSettingsSaved() {
        refreshHeader();
        applyTheme(appContext.settingsService().load().themeMode());
    }

    private void onDataRestored() {
        refreshAll();
        applyTheme(appContext.settingsService().load().themeMode());
    }
}
