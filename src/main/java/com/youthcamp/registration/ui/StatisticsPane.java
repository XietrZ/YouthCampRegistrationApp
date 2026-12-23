package com.youthcamp.registration.ui;

import com.youthcamp.registration.model.SportsStatistics;
import com.youthcamp.registration.service.StatisticsService;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class StatisticsPane extends VBox {

    private final StatisticsService statisticsService;
    private final GridPane grid = new GridPane();

    public StatisticsPane(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                "Sports Statistics",
                "See how many registered participants know how to play each sport."
        );
        Label helper = new Label("Basketball is recorded for male participants. Volleyball is recorded for female participants. Chess is recorded for everyone.");
        helper.getStyleClass().add("helper-line");
        helper.setWrapText(true);

        grid.setHgap(16);
        grid.setVgap(16);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);

        VBox page = new VBox(16, header, helper, grid);
        getChildren().add(UiSupport.pageScroll(page));
        VBox.setVgrow(getChildren().getFirst(), Priority.ALWAYS);
        refresh();
    }

    public void refresh() {
        SportsStatistics stats = statisticsService.sportsStatistics();
        grid.getChildren().clear();
        grid.add(statCard("Male participants", Integer.toString(stats.maleCount()), "Registered male campers"), 0, 0);
        grid.add(statCard("Female participants", Integer.toString(stats.femaleCount()), "Registered female campers"), 1, 0);
        grid.add(progressCard("Basketball", "Male participants", stats.basketballYes(), stats.basketballAnswered()), 0, 1);
        grid.add(progressCard("Volleyball", "Female participants", stats.volleyballYes(), stats.volleyballAnswered()), 1, 1);
        grid.add(progressCard("Chess", "Everyone", stats.chessYes(), stats.chessAnswered()), 0, 2);
        grid.add(statCard(
                "Chess by sex",
                stats.chessMaleYes() + " / " + stats.chessFemaleYes(),
                "Male / female participants who know how to play chess"
        ), 1, 2);
    }

    private VBox statCard(String title, String value, String caption) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-label");
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("helper-line");
        captionLabel.setWrapText(true);
        VBox card = new VBox(8, titleLabel, valueLabel, captionLabel);
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox progressCard(String title, String audience, int yes, int total) {
        int percent = total == 0 ? 0 : (int) Math.round((yes * 100.0) / total);
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        Label audienceLabel = new Label(audience);
        audienceLabel.getStyleClass().add("stat-label");
        Label percentLabel = new Label(percent + "%");
        percentLabel.getStyleClass().add("stat-value");
        HBox heading = new HBox(12, new VBox(4, titleLabel, audienceLabel), percentLabel);
        heading.setSpacing(12);
        Label valueLabel = new Label(yes + " of " + total + " know how to play");
        valueLabel.getStyleClass().add("helper-line");
        ProgressBar bar = new ProgressBar(total == 0 ? 0 : (double) yes / total);
        bar.setMaxWidth(Double.MAX_VALUE);
        VBox card = new VBox(10, heading, valueLabel, bar);
        card.getStyleClass().add("stat-card");
        card.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
