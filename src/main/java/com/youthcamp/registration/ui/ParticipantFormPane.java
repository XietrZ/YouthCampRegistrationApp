package com.youthcamp.registration.ui;

import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;
import com.youthcamp.registration.model.Team;
import com.youthcamp.registration.service.ParticipantService;
import com.youthcamp.registration.validation.ValidationException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

public class ParticipantFormPane extends VBox {

    private final ParticipantService participantService;
    private final boolean editMode;
    private final Participant existing;
    private final Consumer<Participant> onSaved;
    private final Runnable onCancel;

    private final TextField participantIdField = new TextField();
    private final TextField fullNameField = new TextField();
    private final TextField ageField = new TextField();
    private final ComboBox<Sex> sexCombo = new ComboBox<>();
    private final TextField contactField = new TextField();
    private final ComboBox<Team> teamCombo = new ComboBox<>();
    private final TextField registrationDateField = new TextField();

    private final ToggleGroup basketballGroup = new ToggleGroup();
    private final RadioButton basketballYes = radio("Yes", basketballGroup);
    private final RadioButton basketballNo = radio("No", basketballGroup);
    private final VBox basketballBox;

    private final ToggleGroup volleyballGroup = new ToggleGroup();
    private final RadioButton volleyballYes = radio("Yes", volleyballGroup);
    private final RadioButton volleyballNo = radio("No", volleyballGroup);
    private final VBox volleyballBox;

    private final ToggleGroup chessGroup = new ToggleGroup();
    private final RadioButton chessYes = radio("Yes", chessGroup);
    private final RadioButton chessNo = radio("No", chessGroup);

    private final ToggleGroup broughtRiceGroup = new ToggleGroup();
    private final RadioButton broughtRiceYes = radio("Yes", broughtRiceGroup);
    private final RadioButton broughtRiceNo = radio("No", broughtRiceGroup);

    private final Label errorLabel = new Label();
    private final VBox errorBanner = new VBox(errorLabel);

    public ParticipantFormPane(
            ParticipantService participantService,
            Participant existing,
            Consumer<Participant> onSaved,
            Runnable onCancel
    ) {
        this.participantService = participantService;
        this.existing = existing;
        this.editMode = existing != null;
        this.onSaved = onSaved;
        this.onCancel = onCancel;

        getStyleClass().add("content-pane");
        setSpacing(20);
        setPadding(new Insets(28));

        VBox header = UiSupport.pageHeader(
                editMode ? "Edit Participant" : "Register Participant",
                editMode
                        ? "Update participant details, sports, and assigned team."
                        : "Participant ID and registration date are assigned automatically."
        );

        participantIdField.setEditable(false);
        participantIdField.setFocusTraversable(false);
        participantIdField.getStyleClass().add("readonly-field");
        participantIdField.setPromptText("Assigned on save");
        registrationDateField.setEditable(false);
        registrationDateField.setFocusTraversable(false);
        registrationDateField.getStyleClass().add("readonly-field");
        registrationDateField.setText(LocalDate.now().toString());

        sexCombo.getItems().setAll(Sex.MALE, Sex.FEMALE);
        sexCombo.setMaxWidth(Double.MAX_VALUE);
        sexCombo.setPromptText("Select sex");
        sexCombo.valueProperty().addListener((obs, oldValue, newValue) -> applySportVisibility(newValue));

        teamCombo.setMaxWidth(Double.MAX_VALUE);
        teamCombo.setPromptText("Select team");
        teamCombo.setConverter(teamConverter());
        if (editMode) {
            teamCombo.getItems().setAll(participantService.teams());
        }

        basketballBox = sportBox("Knows how to play Basketball", basketballYes, basketballNo);
        volleyballBox = sportBox("Knows how to play Volleyball", volleyballYes, volleyballNo);
        VBox chessBox = sportBox("Knows how to play Chess", chessYes, chessNo);
        VBox broughtRiceBox = sportBox("Brought rice", broughtRiceYes, broughtRiceNo);
        HBox sportsRow = new HBox(12, basketballBox, volleyballBox, chessBox, broughtRiceBox);
        HBox.setHgrow(basketballBox, Priority.ALWAYS);
        HBox.setHgrow(volleyballBox, Priority.ALWAYS);
        HBox.setHgrow(chessBox, Priority.ALWAYS);
        HBox.setHgrow(broughtRiceBox, Priority.ALWAYS);
        basketballBox.setMaxWidth(Double.MAX_VALUE);
        volleyballBox.setMaxWidth(Double.MAX_VALUE);
        chessBox.setMaxWidth(Double.MAX_VALUE);
        broughtRiceBox.setMaxWidth(Double.MAX_VALUE);

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(10);
        ColumnConstraints left = new ColumnConstraints();
        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        ColumnConstraints right = new ColumnConstraints();
        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(left, right);
        grid.add(labeled("Participant ID", participantIdField), 0, 0);
        grid.add(labeled("Registration Date", registrationDateField), 1, 0);
        grid.add(labeled("Full Name", fullNameField), 0, 1, 2, 1);
        grid.add(labeled("Age", ageField), 0, 2);
        grid.add(labeled("Sex", sexCombo), 1, 2);
        grid.add(labeled("Contact Number", contactField), 0, 3, 2, 1);
        if (editMode) {
            grid.add(labeled("Team", teamCombo), 0, 4, 2, 1);
        }

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);
        errorBanner.getStyleClass().add("error-banner");
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);

        Button saveButton = new Button(editMode ? "Save Changes" : "Register Participant");
        saveButton.getStyleClass().add("primary-button");
        saveButton.setDefaultButton(true);
        saveButton.setOnAction(event -> save());

        Button cancelButton = new Button(editMode ? "Cancel" : "Clear Form");
        cancelButton.getStyleClass().add("ghost-button");
        cancelButton.setOnAction(event -> {
            if (editMode) {
                onCancel.run();
            } else {
                resetForm();
            }
        });

        HBox actions = new HBox(10, saveButton, cancelButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        Label detailsTitle = new Label("Participant details");
        detailsTitle.getStyleClass().add("section-title");
        Label sportsTitle = new Label("Sports participation");
        sportsTitle.getStyleClass().add("section-title");
        Label sportsHint = new Label("Basketball is asked for male participants. Volleyball is asked for female participants. Chess and Brought rice are asked for everyone.");
        sportsHint.getStyleClass().add("helper-line");
        sportsHint.setWrapText(true);

        VBox formCard = new VBox(12, detailsTitle, grid, sportsTitle, sportsHint, sportsRow, errorBanner);
        formCard.getStyleClass().add("card");

        VBox page = new VBox(20, header, formCard);
        getChildren().addAll(UiSupport.pageScroll(page), actions);
        VBox.setVgrow(getChildren().getFirst(), Priority.ALWAYS);

        if (editMode) {
            populate(existing);
        } else {
            applySportVisibility(null);
        }
    }

    private void save() {
        hideError();
        try {
            ParticipantDraft draft = readDraft();
            Participant saved = editMode
                    ? participantService.update(existing.id(), draft)
                    : participantService.register(draft);
            if (!editMode) {
                resetForm();
            }
            onSaved.accept(saved);
        } catch (ValidationException exception) {
            showError(String.join("\n", exception.errors()));
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private ParticipantDraft readDraft() {
        Integer age = null;
        String ageText = ageField.getText() == null ? "" : ageField.getText().trim();
        if (!ageText.isEmpty()) {
            try {
                age = Integer.parseInt(ageText);
            } catch (NumberFormatException exception) {
                throw new ValidationException(List.of("Age must be a whole number."));
            }
        }
        Long teamId = editMode && teamCombo.getValue() != null ? teamCombo.getValue().id() : null;
        if (editMode && teamId == null) {
            throw new ValidationException(List.of("Team is required."));
        }
        return new ParticipantDraft(
                fullNameField.getText(),
                age,
                sexCombo.getValue(),
                contactField.getText(),
                selected(basketballGroup),
                selected(volleyballGroup),
                selected(chessGroup),
                selected(broughtRiceGroup),
                teamId
        );
    }

    private void populate(Participant participant) {
        participantIdField.setText(participant.participantId());
        fullNameField.setText(participant.fullName());
        ageField.setText(Integer.toString(participant.age()));
        sexCombo.setValue(participant.sex());
        contactField.setText(participant.contactNumber());
        registrationDateField.setText(participant.registrationDate().toString());
        teamCombo.getItems().stream()
                .filter(team -> participant.teamId() != null && team.id() == participant.teamId())
                .findFirst()
                .ifPresent(teamCombo::setValue);
        select(basketballGroup, basketballYes, basketballNo, participant.basketball());
        select(volleyballGroup, volleyballYes, volleyballNo, participant.volleyball());
        select(chessGroup, chessYes, chessNo, participant.chess());
        select(broughtRiceGroup, broughtRiceYes, broughtRiceNo, participant.broughtRice());
        applySportVisibility(participant.sex());
    }

    private void resetForm() {
        participantIdField.clear();
        fullNameField.clear();
        ageField.clear();
        sexCombo.setValue(null);
        contactField.clear();
        registrationDateField.setText(LocalDate.now().toString());
        basketballGroup.selectToggle(null);
        volleyballGroup.selectToggle(null);
        chessGroup.selectToggle(null);
        broughtRiceGroup.selectToggle(null);
        hideError();
        applySportVisibility(null);
    }

    private void applySportVisibility(Sex sex) {
        boolean male = sex == Sex.MALE;
        boolean female = sex == Sex.FEMALE;
        setVisibleManaged(basketballBox, male);
        setVisibleManaged(volleyballBox, female);
        if (!male) {
            basketballGroup.selectToggle(null);
        }
        if (!female) {
            volleyballGroup.selectToggle(null);
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorBanner.setVisible(true);
        errorBanner.setManaged(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorBanner.setVisible(false);
        errorBanner.setManaged(false);
    }

    private static void setVisibleManaged(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    private static Boolean selected(ToggleGroup group) {
        if (group.getSelectedToggle() == null) {
            return null;
        }
        return Boolean.TRUE.equals(group.getSelectedToggle().getUserData());
    }

    private static void select(ToggleGroup group, RadioButton yes, RadioButton no, Boolean value) {
        group.selectToggle(null);
        if (Boolean.TRUE.equals(value)) {
            yes.setSelected(true);
        } else if (Boolean.FALSE.equals(value)) {
            no.setSelected(true);
        }
    }

    private static RadioButton radio(String text, ToggleGroup group) {
        RadioButton button = new RadioButton(text);
        button.setToggleGroup(group);
        button.setUserData("Yes".equals(text));
        return button;
    }

    private static VBox sportBox(String label, RadioButton yes, RadioButton no) {
        Label title = new Label(label);
        title.getStyleClass().add("field-label");
        HBox options = new HBox(10, yes, no);
        VBox box = new VBox(10, title, options);
        box.getStyleClass().add("sport-box");
        return box;
    }

    private static VBox labeled(String label, javafx.scene.Node field) {
        Label title = new Label(label);
        title.getStyleClass().add("field-label");
        VBox box = new VBox(6, title, field);
        GridPane.setHgrow(box, Priority.ALWAYS);
        if (field instanceof TextField textField) {
            textField.setMaxWidth(Double.MAX_VALUE);
        }
        if (field instanceof ComboBox<?> comboBox) {
            comboBox.setMaxWidth(Double.MAX_VALUE);
        }
        return box;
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
}
