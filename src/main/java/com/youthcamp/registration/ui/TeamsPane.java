package com.youthcamp.registration.ui;

import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.TeamSummary;
import com.youthcamp.registration.service.TeamAssignmentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class TeamsPane extends VBox {

    private final TeamAssignmentService teamAssignmentService;
    private final FlowPane teamButtons = new FlowPane(8, 8);
    private final Label teamTitle = new Label("Select a team");
    private final Label teamStats = new Label();
    private final TableView<Participant> membersTable = new TableView<>();
    private final VBox emptyState = UiSupport.emptyState(
            "No members on this team",
            "This team is ready and will receive participants as registration continues."
    );
    private final List<TeamSummary> summaries = new ArrayList<>();
    private final ToggleGroup teamToggleGroup = new ToggleGroup();
    private long selectedTeamId = -1;

    public TeamsPane(TeamAssignmentService teamAssignmentService) {
        this.teamAssignmentService = teamAssignmentService;
        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                "Teams",
                "Participants are assigned automatically across 12 teams so size and sports skills stay balanced."
        );

        teamTitle.getStyleClass().add("section-title");
        teamStats.getStyleClass().add("helper-line");
        teamStats.setWrapText(true);
        configureTable();
        membersTable.setPlaceholder(emptyState);
        VBox.setVgrow(membersTable, Priority.ALWAYS);

        VBox listCard = new VBox(12, section("All teams"), teamButtons);
        listCard.getStyleClass().add("card");

        VBox detailCard = new VBox(12, teamTitle, teamStats, membersTable);
        detailCard.getStyleClass().add("card");
        VBox.setVgrow(detailCard, Priority.ALWAYS);

        VBox body = new VBox(16, listCard, detailCard);
        VBox.setVgrow(body, Priority.ALWAYS);

        getChildren().addAll(header, body);
        refresh();
    }

    public void refresh() {
        summaries.clear();
        summaries.addAll(teamAssignmentService.summaries());
        if (summaries.stream().noneMatch(summary -> summary.team().id() == selectedTeamId) && !summaries.isEmpty()) {
            selectedTeamId = summaries.getFirst().team().id();
        }
        rebuildTeamButtons();
        showTeam(selectedSummary());
    }

    private void rebuildTeamButtons() {
        teamButtons.getChildren().clear();
        teamToggleGroup.getToggles().clear();
        for (TeamSummary summary : summaries) {
            ToggleButton button = new ToggleButton(summary.team().name() + "  •  " + summary.memberCount() + " members");
            button.getStyleClass().add("team-chip");
            button.setToggleGroup(teamToggleGroup);
            button.setSelected(summary.team().id() == selectedTeamId);
            button.setOnAction(event -> {
                selectedTeamId = summary.team().id();
                button.setSelected(true);
                showTeam(summary);
            });
            teamButtons.getChildren().add(button);
        }
    }

    private TeamSummary selectedSummary() {
        return summaries.stream()
                .filter(summary -> summary.team().id() == selectedTeamId)
                .findFirst()
                .orElse(null);
    }

    private void showTeam(TeamSummary summary) {
        if (summary == null) {
            teamTitle.setText("Select a team");
            teamStats.setText("");
            membersTable.getItems().clear();
            return;
        }
        teamTitle.setText(summary.team().name());
        teamStats.setText(summary.memberCount() + " members  •  "
                + summary.maleCount() + " male  •  "
                + summary.femaleCount() + " female  •  "
                + summary.basketballYes() + " basketball  •  "
                + summary.volleyballYes() + " volleyball  •  "
                + summary.chessYes() + " chess");
        membersTable.getItems().setAll(summary.members());
    }

    @SuppressWarnings("unchecked")
    private void configureTable() {
        membersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        membersTable.getColumns().addAll(
                column("Participant ID", Participant::participantId, 120),
                column("Full Name", Participant::fullName, 160),
                column("Sex", participant -> participant.sex().displayName(), 80),
                column("Age", participant -> Integer.toString(participant.age()), 60),
                column("Basketball", Participant::basketballLabel, 100),
                column("Volleyball", Participant::volleyballLabel, 100),
                column("Chess", Participant::chessLabel, 80)
        );
    }

    private TableColumn<Participant, String> column(String title, java.util.function.Function<Participant, String> mapper, double width) {
        TableColumn<Participant, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(mapper.apply(data.getValue())));
        column.setPrefWidth(width);
        column.setMinWidth(56);
        return column;
    }

    private static Label section(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }
}
