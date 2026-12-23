package com.youthcamp.registration.ui;

import com.youthcamp.registration.model.DashboardSummary;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.service.SettingsService;
import com.youthcamp.registration.service.StatisticsService;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class DashboardPane extends VBox {

    private final StatisticsService statisticsService;
    private final SettingsService settingsService;
    private final Label campNameLabel = new Label();
    private final GridPane cards = new GridPane();
    private final TableView<Participant> recentTable = new TableView<>();
    private final VBox emptyState = UiSupport.emptyState(
            "No registrations yet",
            "Register the first participant to see recent activity on this dashboard."
    );
    private final StackPane tableHost = new StackPane();

    public DashboardPane(StatisticsService statisticsService, SettingsService settingsService) {
        this.statisticsService = statisticsService;
        this.settingsService = settingsService;
        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        Label title = new Label("Dashboard");
        title.getStyleClass().add("page-title");
        campNameLabel.getStyleClass().add("page-subtitle");
        cards.setHgap(12);
        cards.setVgap(12);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(33.33);
            column.setHgrow(Priority.ALWAYS);
            cards.getColumnConstraints().add(column);
        }

        configureTable();
        recentTable.setPlaceholder(emptyState);
        tableHost.getChildren().add(recentTable);
        VBox.setVgrow(tableHost, Priority.ALWAYS);
        VBox.setVgrow(recentTable, Priority.ALWAYS);

        Label recentTitle = new Label("Recent Registrations");
        recentTitle.getStyleClass().add("section-title");
        Label recentCaption = new Label("Latest participant records saved in the local database. Participants are assigned across 12 teams.");
        recentCaption.getStyleClass().add("section-caption");
        VBox tableCard = new VBox(12, recentTitle, recentCaption, tableHost);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        VBox.setVgrow(tableHost, Priority.ALWAYS);

        getChildren().addAll(title, campNameLabel, cards, tableCard);
        refresh();
    }

    public void refresh() {
        campNameLabel.setText(settingsService.load().campName());
        DashboardSummary summary = statisticsService.dashboardSummary();
        cards.getChildren().setAll(
                card("Total Participants", summary.totalParticipants()),
                card("Male", summary.maleCount()),
                card("Female", summary.femaleCount()),
                card("Play Basketball", summary.basketballYes()),
                card("Play Volleyball", summary.volleyballYes()),
                card("Play Chess", summary.chessYes())
        );
        for (int i = 0; i < cards.getChildren().size(); i++) {
            GridPane.setColumnIndex(cards.getChildren().get(i), i % 3);
            GridPane.setRowIndex(cards.getChildren().get(i), i / 3);
            GridPane.setHgrow(cards.getChildren().get(i), Priority.ALWAYS);
        }
        recentTable.getItems().setAll(summary.recentRegistrations());
    }

    private HBox card(String label, int value) {
        Region accent = new Region();
        accent.getStyleClass().add("stat-accent");
        Label valueLabel = new Label(Integer.toString(value));
        valueLabel.getStyleClass().add("stat-value");
        Label caption = new Label(label);
        caption.getStyleClass().add("stat-label");
        VBox text = new VBox(4, valueLabel, caption);
        HBox card = new HBox(12, accent, text);
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        recentTable.getColumns().addAll(
                column("Participant ID", Participant::participantId),
                column("Full Name", Participant::fullName),
                column("Sex", participant -> participant.sex().displayName()),
                column("Age", participant -> Integer.toString(participant.age())),
                column("Team", Participant::teamLabel),
                column("Registered", participant -> participant.registrationDate().toString())
        );
    }

    private TableColumn<Participant, String> column(String title, java.util.function.Function<Participant, String> mapper) {
        TableColumn<Participant, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        return column;
    }
}
