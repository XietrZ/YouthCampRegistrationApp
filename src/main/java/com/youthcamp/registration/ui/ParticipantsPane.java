package com.youthcamp.registration.ui;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.service.ExportService;
import com.youthcamp.registration.service.ParticipantService;
import com.youthcamp.registration.service.SettingsService;
import com.youthcamp.registration.service.TeamAssignmentService;
import com.youthcamp.registration.util.ParticipantListFilter;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

public class ParticipantsPane extends VBox {

    private static final String ALL_TEAMS = "All teams";
    private static final String SHOW_ALL = "All";

    private final ParticipantService participantService;
    private final ExportService exportService;
    private final SettingsService settingsService;
    private final TeamAssignmentService teamAssignmentService;
    private final AppPaths appPaths;
    private final Consumer<Participant> onEdit;
    private final Runnable onDataChanged;

    private final TextField searchField = new TextField();
    private final ComboBox<String> showFilter = new ComboBox<>();
    private final ComboBox<String> teamFilter = new ComboBox<>();
    private final ToggleButton basketballFilter = sportFilter("Basketball");
    private final ToggleButton volleyballFilter = sportFilter("Volleyball");
    private final ToggleButton chessFilter = sportFilter("Chess");
    private final TableView<Participant> lockedTable = new TableView<>();
    private final TableView<Participant> table = new TableView<>();
    private final Region lockedScrollPad = new Region();
    private boolean syncingSelection;
    private boolean scrollBound;
    private final Label statusLabel = new Label();
    private final VBox emptyState = UiSupport.emptyState(
            "No participants yet",
            "Registered campers will appear here after you add them from Register Participant."
    );
    private final VBox noResultsState = UiSupport.emptyState(
            "No matching participants",
            "Try a different search, team, sport, or show filter."
    );

    private boolean updatingFilters;

    public ParticipantsPane(
            ParticipantService participantService,
            ExportService exportService,
            SettingsService settingsService,
            TeamAssignmentService teamAssignmentService,
            AppPaths appPaths,
            Consumer<Participant> onEdit,
            Runnable onDataChanged
    ) {
        this.participantService = participantService;
        this.exportService = exportService;
        this.settingsService = settingsService;
        this.teamAssignmentService = teamAssignmentService;
        this.appPaths = appPaths;
        this.onEdit = onEdit;
        this.onDataChanged = onDataChanged;

        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                "Participants",
                "View, search, filter, edit, delete, and export registered participants."
        );

        searchField.setPromptText("Search by ID, name, contact, sex, or team");
        searchField.setPrefWidth(440);
        searchField.setMinWidth(320);
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refresh());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button editButton = new Button("Edit");
        editButton.getStyleClass().add("secondary-button");
        editButton.setOnAction(event -> editSelected());

        Button deleteButton = new Button("Delete");
        deleteButton.getStyleClass().add("danger-button");
        deleteButton.setOnAction(event -> deleteSelected());

        Button exportButton = new Button("Export CSV");
        exportButton.getStyleClass().add("primary-button");
        exportButton.setOnAction(event -> exportCsv(participantService.findAll(), "youth-camp-participants-" + LocalDate.now() + ".csv"));

        Button exportTeamButton = new Button("Export by Team");
        exportTeamButton.getStyleClass().add("secondary-button");
        exportTeamButton.setOnAction(event -> exportByTeam());

        HBox actions = new HBox(8, editButton, deleteButton, exportTeamButton, exportButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        FlowPane toolbar = new FlowPane(12, 10, searchField, actions);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        configureFilters();
        FlowPane filters = new FlowPane(10, 10,
                labeledFilter("Show", showFilter),
                teamFilterControl(),
                basketballFilter,
                volleyballFilter,
                chessFilter
        );
        filters.setAlignment(Pos.CENTER_LEFT);

        configureTable();
        VBox lockedHost = new VBox(lockedTable, lockedScrollPad);
        lockedHost.setPrefWidth(308);
        lockedHost.setMinWidth(308);
        lockedHost.setMaxWidth(308);
        Rectangle hostClip = new Rectangle();
        hostClip.widthProperty().bind(lockedHost.widthProperty());
        hostClip.heightProperty().bind(lockedHost.heightProperty());
        lockedHost.setClip(hostClip);
        VBox.setVgrow(lockedTable, Priority.ALWAYS);
        HBox tableHost = new HBox(lockedHost, table);
        HBox.setHgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableHost, Priority.ALWAYS);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(lockedHost, Priority.ALWAYS);
        statusLabel.getStyleClass().add("status-label");

        VBox tableCard = new VBox(12, toolbar, filters, tableHost, statusLabel);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        getChildren().addAll(header, tableCard);
        refresh();
    }

    public void refresh() {
        reloadTeamFilter();
        List<Participant> searched = participantService.search(searchField.getText());
        List<Participant> filtered = ParticipantListFilter.apply(
                searched,
                selectedTeamName(),
                basketballFilter.isSelected(),
                volleyballFilter.isSelected(),
                chessFilter.isSelected(),
                selectedShowLimit()
        );
        table.getItems().setAll(filtered);
        lockedTable.getItems().setAll(filtered);
        boolean filtering = isFiltering();
        table.setPlaceholder(filtering ? noResultsState : emptyState);
        lockedTable.setPlaceholder(new Label());
        Platform.runLater(this::bindVerticalScroll);
        int shown = filtered.size();
        int matched = ParticipantListFilter.apply(
                searched,
                selectedTeamName(),
                basketballFilter.isSelected(),
                volleyballFilter.isSelected(),
                chessFilter.isSelected(),
                null
        ).size();
        if (shown < matched) {
            statusLabel.setText("Showing " + shown + " of " + matched + " participants");
        } else {
            statusLabel.setText(matched + (matched == 1 ? " participant" : " participants"));
        }
        updateSportHeaderStyles();
    }

    private void configureFilters() {
        showFilter.getItems().setAll(SHOW_ALL, "5", "10", "20");
        showFilter.setValue(SHOW_ALL);
        showFilter.setPrefWidth(110);
        showFilter.valueProperty().addListener((obs, oldValue, newValue) -> refreshIfReady());

        teamFilter.setPrefWidth(160);
        teamFilter.valueProperty().addListener((obs, oldValue, newValue) -> refreshIfReady());

        basketballFilter.setOnAction(event -> refresh());
        volleyballFilter.setOnAction(event -> refresh());
        chessFilter.setOnAction(event -> refresh());
    }

    private void reloadTeamFilter() {
        updatingFilters = true;
        String selected = teamFilter.getValue();
        teamFilter.getItems().setAll(ALL_TEAMS);
        for (Team team : teamAssignmentService.teams()) {
            teamFilter.getItems().add(team.name());
        }
        if (selected != null && teamFilter.getItems().contains(selected)) {
            teamFilter.setValue(selected);
        } else {
            teamFilter.setValue(ALL_TEAMS);
        }
        updatingFilters = false;
    }

    private void refreshIfReady() {
        if (!updatingFilters) {
            refresh();
        }
    }

    private void editSelected() {
        Participant selected = selectedParticipant();
        if (selected == null) {
            Dialogs.error(window(), "No participant selected", "Select a participant to edit.");
            return;
        }
        onEdit.accept(selected);
    }

    private void deleteSelected() {
        Participant selected = selectedParticipant();
        if (selected == null) {
            Dialogs.error(window(), "No participant selected", "Select a participant to delete.");
            return;
        }
        AppSettings settings = settingsService.load();
        if (settings.confirmDelete()) {
            boolean confirmed = Dialogs.confirm(
                    window(),
                    "Delete participant",
                    "Delete " + selected.fullName() + " (" + selected.participantId() + ")? This cannot be undone."
            );
            if (!confirmed) {
                return;
            }
        }
        participantService.delete(selected.id());
        refresh();
        onDataChanged.run();
    }

    private void exportByTeam() {
        Optional<Team> team = selectedTeam();
        if (team.isEmpty()) {
            team = Dialogs.chooseTeam(window(), teamAssignmentService.teams());
        }
        if (team.isEmpty()) {
            return;
        }
        Team selected = team.get();
        List<Participant> members = participantService.findAll().stream()
                .filter(participant -> selected.id() == (participant.teamId() == null ? -1 : participant.teamId()))
                .toList();
        String fileSafeName = selected.name().toLowerCase(Locale.ROOT).replace(' ', '-');
        exportCsv(members, "youth-camp-" + fileSafeName + "-" + LocalDate.now() + ".csv");
    }

    private void exportCsv(List<Participant> participants, String fileName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Participants to CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        chooser.setInitialDirectory(appPaths.exportDirectory().toFile());
        chooser.setInitialFileName(fileName);
        var file = chooser.showSaveDialog(window());
        if (file == null) {
            return;
        }
        try {
            exportService.exportParticipants(Path.of(file.toURI()), participants);
            Dialogs.info(window(), "Export complete", "Participants were exported to:\n" + file.getAbsolutePath());
        } catch (RuntimeException exception) {
            Dialogs.error(window(), "Export failed", exception.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        lockedTable.getStyleClass().add("locked-table");
        lockedTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        lockedTable.getColumns().addAll(
                column("Participant ID", Participant::participantId, 120),
                column("Full Name", Participant::fullName, 180)
        );
        lockedTable.setPrefWidth(308);
        lockedTable.setMinWidth(308);
        lockedTable.setMaxWidth(308);
        lockedScrollPad.setMinHeight(0);
        lockedScrollPad.setPrefHeight(0);

        table.getStyleClass().add("scroll-table");
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
                column("Age", participant -> Integer.toString(participant.age()), 70),
                column("Sex", participant -> participant.sex().displayName(), 90),
                column("Contact", Participant::contactNumber, 140),
                sportColumn("Basketball", Participant::basketballLabel, basketballFilter, 140),
                sportColumn("Volleyball", Participant::volleyballLabel, volleyballFilter, 140),
                sportColumn("Chess", Participant::chessLabel, chessFilter, 100),
                column("Brought rice", Participant::broughtRiceLabel, 130),
                column("Team", Participant::teamLabel, 110),
                column("Registered", participant -> participant.registrationDate().toString(), 120)
        );

        lockedTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> syncSelection(table, newValue));
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> syncSelection(lockedTable, newValue));
        lockedTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                editSelected();
            }
        });
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                editSelected();
            }
        });
        lockedTable.skinProperty().addListener((obs, oldValue, newValue) -> Platform.runLater(this::bindVerticalScroll));
        table.skinProperty().addListener((obs, oldValue, newValue) -> Platform.runLater(this::bindVerticalScroll));
    }

    private TableColumn<Participant, String> column(String title, java.util.function.Function<Participant, String> mapper, double width) {
        TableColumn<Participant, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        column.setPrefWidth(width);
        column.setMinWidth(width);
        return column;
    }

    private TableColumn<Participant, String> sportColumn(
            String title,
            java.util.function.Function<Participant, String> mapper,
            ToggleButton filter,
            double width
    ) {
        TableColumn<Participant, String> column = column(title, mapper, width);
        column.setSortable(false);
        Label header = new Label(title);
        header.getStyleClass().add("column-filter-header");
        header.setMinWidth(Region.USE_PREF_SIZE);
        header.setOnMouseClicked(event -> {
            filter.setSelected(!filter.isSelected());
            refresh();
            event.consume();
        });
        column.setGraphic(header);
        column.setText(null);
        return column;
    }

    private void updateSportHeaderStyles() {
        updateSportHeaderStyle(3, basketballFilter.isSelected());
        updateSportHeaderStyle(4, volleyballFilter.isSelected());
        updateSportHeaderStyle(5, chessFilter.isSelected());
    }

    private void updateSportHeaderStyle(int columnIndex, boolean active) {
        if (columnIndex >= table.getColumns().size()) {
            return;
        }
        if (table.getColumns().get(columnIndex).getGraphic() instanceof Label header) {
            header.getStyleClass().remove("column-filter-header-active");
            if (active) {
                header.getStyleClass().add("column-filter-header-active");
            }
        }
    }

    private String selectedTeamName() {
        String value = teamFilter.getValue();
        if (value == null || ALL_TEAMS.equals(value)) {
            return null;
        }
        return value;
    }

    private Optional<Team> selectedTeam() {
        String teamName = selectedTeamName();
        if (teamName == null) {
            return Optional.empty();
        }
        return teamAssignmentService.teams().stream()
                .filter(team -> teamName.equals(team.name()))
                .findFirst();
    }

    private Integer selectedShowLimit() {
        String value = showFilter.getValue();
        if (value == null || SHOW_ALL.equals(value)) {
            return null;
        }
        return Integer.parseInt(value);
    }

    private boolean isFiltering() {
        boolean searching = searchField.getText() != null && !searchField.getText().isBlank();
        return searching
                || selectedTeamName() != null
                || basketballFilter.isSelected()
                || volleyballFilter.isSelected()
                || chessFilter.isSelected();
    }

    private static ToggleButton sportFilter(String text) {
        ToggleButton button = new ToggleButton(text);
        button.getStyleClass().add("team-chip");
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setPrefWidth("Volleyball".equals(text) ? 118 : "Basketball".equals(text) ? 118 : 88);
        return button;
    }

    private static VBox labeledFilter(String label, ComboBox<String> comboBox) {
        Label title = new Label(label);
        title.getStyleClass().add("field-label");
        VBox box = new VBox(4, title, comboBox);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private VBox teamFilterControl() {
        Button previousTeam = new Button("<");
        previousTeam.getStyleClass().add("secondary-button");
        previousTeam.setOnAction(event -> shiftTeam(-1));

        Button nextTeam = new Button(">");
        nextTeam.getStyleClass().add("secondary-button");
        nextTeam.setOnAction(event -> shiftTeam(1));

        HBox stepper = new HBox(6, previousTeam, teamFilter, nextTeam);
        stepper.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Team");
        title.getStyleClass().add("field-label");
        VBox box = new VBox(4, title, stepper);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void shiftTeam(int delta) {
        if (teamFilter.getItems().isEmpty()) {
            return;
        }
        int index = teamFilter.getItems().indexOf(teamFilter.getValue());
        if (index < 0) {
            index = 0;
        }
        int next = Math.floorMod(index + delta, teamFilter.getItems().size());
        teamFilter.setValue(teamFilter.getItems().get(next));
    }

    private Participant selectedParticipant() {
        Participant selected = table.getSelectionModel().getSelectedItem();
        return selected != null ? selected : lockedTable.getSelectionModel().getSelectedItem();
    }

    private void syncSelection(TableView<Participant> target, Participant participant) {
        if (syncingSelection) {
            return;
        }
        syncingSelection = true;
        if (participant == null) {
            target.getSelectionModel().clearSelection();
        } else {
            target.getSelectionModel().select(participant);
        }
        syncingSelection = false;
    }

    private void bindVerticalScroll() {
        ScrollBar lockedBar = scrollBar(lockedTable, Orientation.VERTICAL);
        ScrollBar mainBar = scrollBar(table, Orientation.VERTICAL);
        if (lockedBar == null || mainBar == null) {
            return;
        }
        if (!scrollBound) {
            lockedBar.valueProperty().bindBidirectional(mainBar.valueProperty());
            scrollBound = true;
        }
        hideScrollBar(lockedTable, Orientation.VERTICAL);
        hideScrollBar(lockedTable, Orientation.HORIZONTAL);
        ScrollBar horizontalBar = scrollBar(table, Orientation.HORIZONTAL);
        if (horizontalBar != null && horizontalBar.isVisible()) {
            lockedScrollPad.setPrefHeight(horizontalBar.getHeight() > 0 ? horizontalBar.getHeight() : 12);
            lockedScrollPad.setMinHeight(lockedScrollPad.getPrefHeight());
        } else {
            lockedScrollPad.setPrefHeight(0);
            lockedScrollPad.setMinHeight(0);
        }
    }

    private static ScrollBar scrollBar(TableView<?> tableView, Orientation orientation) {
        for (Node node : tableView.lookupAll(".scroll-bar")) {
            if (node instanceof ScrollBar bar && bar.getOrientation() == orientation) {
                return bar;
            }
        }
        return null;
    }

    private static void hideScrollBar(TableView<?> tableView, Orientation orientation) {
        ScrollBar bar = scrollBar(tableView, orientation);
        if (bar != null) {
            bar.setVisible(false);
            bar.setManaged(false);
        }
    }

    private Window window() {
        return getScene() == null ? null : getScene().getWindow();
    }
}
