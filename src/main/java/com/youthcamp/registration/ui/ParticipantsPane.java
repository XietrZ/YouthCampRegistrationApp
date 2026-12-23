package com.youthcamp.registration.ui;

import com.youthcamp.registration.config.AppPaths;
import com.youthcamp.registration.model.AppSettings;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.service.ExportService;
import com.youthcamp.registration.service.ParticipantService;
import com.youthcamp.registration.service.SettingsService;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.function.Consumer;

public class ParticipantsPane extends VBox {

    private final ParticipantService participantService;
    private final ExportService exportService;
    private final SettingsService settingsService;
    private final AppPaths appPaths;
    private final Consumer<Participant> onEdit;
    private final Runnable onDataChanged;

    private final TextField searchField = new TextField();
    private final TableView<Participant> table = new TableView<>();
    private final Label statusLabel = new Label();
    private final VBox emptyState = UiSupport.emptyState(
            "No participants yet",
            "Registered campers will appear here after you add them from Register Participant."
    );
    private final VBox noResultsState = UiSupport.emptyState(
            "No matching participants",
            "Try a different ID, name, contact number, or sex."
    );

    public ParticipantsPane(
            ParticipantService participantService,
            ExportService exportService,
            SettingsService settingsService,
            AppPaths appPaths,
            Consumer<Participant> onEdit,
            Runnable onDataChanged
    ) {
        this.participantService = participantService;
        this.exportService = exportService;
        this.settingsService = settingsService;
        this.appPaths = appPaths;
        this.onEdit = onEdit;
        this.onDataChanged = onDataChanged;

        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                "Participants",
                "View, search, edit, delete, and export registered participants."
        );

        searchField.setPromptText("Search by ID, name, contact number, sex, or team");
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
        exportButton.setOnAction(event -> exportCsv());

        HBox actions = new HBox(8, editButton, deleteButton, exportButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(12, searchField, spacer, actions);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        configureTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        statusLabel.getStyleClass().add("status-label");

        VBox tableCard = new VBox(12, toolbar, table, statusLabel);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        getChildren().addAll(header, tableCard);
        refresh();
    }

    public void refresh() {
        table.getItems().setAll(participantService.search(searchField.getText()));
        boolean searching = searchField.getText() != null && !searchField.getText().isBlank();
        table.setPlaceholder(searching ? noResultsState : emptyState);
        int count = table.getItems().size();
        statusLabel.setText(count + (count == 1 ? " participant" : " participants"));
    }

    private void editSelected() {
        Participant selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.error(window(), "No participant selected", "Select a participant to edit.");
            return;
        }
        onEdit.accept(selected);
    }

    private void deleteSelected() {
        Participant selected = table.getSelectionModel().getSelectedItem();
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

    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Participants to CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        chooser.setInitialDirectory(appPaths.exportDirectory().toFile());
        chooser.setInitialFileName("youth-camp-participants-" + LocalDate.now() + ".csv");
        var file = chooser.showSaveDialog(window());
        if (file == null) {
            return;
        }
        try {
            exportService.exportParticipants(Path.of(file.toURI()), participantService.findAll());
            Dialogs.info(window(), "Export complete", "Participants were exported to:\n" + file.getAbsolutePath());
        } catch (RuntimeException exception) {
            Dialogs.error(window(), "Export failed", exception.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().addAll(
                column("Participant ID", Participant::participantId),
                column("Full Name", Participant::fullName),
                column("Age", participant -> Integer.toString(participant.age())),
                column("Sex", participant -> participant.sex().displayName()),
                column("Contact", Participant::contactNumber),
                column("Basketball", Participant::basketballLabel),
                column("Volleyball", Participant::volleyballLabel),
                column("Chess", Participant::chessLabel),
                column("Team", Participant::teamLabel),
                column("Registered", participant -> participant.registrationDate().toString())
        );
        table.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                editSelected();
            }
        });
    }

    private TableColumn<Participant, String> column(String title, java.util.function.Function<Participant, String> mapper) {
        TableColumn<Participant, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        return column;
    }

    private Window window() {
        return getScene() == null ? null : getScene().getWindow();
    }
}
