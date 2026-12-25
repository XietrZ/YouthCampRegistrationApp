package com.youthcamp.registration.validation;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class ParticipantValidator {

    private static final Pattern CONTACT_PATTERN = Pattern.compile("^[0-9+()\\-\\s]+$");

    public void validate(ParticipantDraft draft) {
        List<String> errors = collectErrors(draft);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public List<String> collectErrors(ParticipantDraft draft) {
        List<String> errors = new ArrayList<>();
        if (draft == null) {
            errors.add("Participant details are required.");
            return errors;
        }

        String fullName = draft.fullName() == null ? "" : draft.fullName().trim();
        if (fullName.isEmpty()) {
            errors.add("Full name is required.");
        } else if (fullName.length() < AppConstants.MIN_NAME_LENGTH || fullName.length() > AppConstants.MAX_NAME_LENGTH) {
            errors.add("Full name must be between " + AppConstants.MIN_NAME_LENGTH + " and " + AppConstants.MAX_NAME_LENGTH + " characters.");
        }

        if (draft.age() == null) {
            errors.add("Age is required.");
        } else if (draft.age() < AppConstants.MIN_AGE || draft.age() > AppConstants.MAX_AGE) {
            errors.add("Age must be between " + AppConstants.MIN_AGE + " and " + AppConstants.MAX_AGE + ".");
        }

        if (draft.sex() == null) {
            errors.add("Sex is required.");
        }

        String contact = draft.contactNumber() == null ? "" : draft.contactNumber().trim();
        if (contact.isEmpty()) {
            errors.add("Contact number is required.");
        } else if (contact.length() < AppConstants.MIN_CONTACT_LENGTH || contact.length() > AppConstants.MAX_CONTACT_LENGTH) {
            errors.add("Contact number must be between " + AppConstants.MIN_CONTACT_LENGTH + " and " + AppConstants.MAX_CONTACT_LENGTH + " characters.");
        } else if (!CONTACT_PATTERN.matcher(contact).matches()) {
            errors.add("Contact number may contain only digits, spaces, +, -, and parentheses.");
        }

        if (draft.chess() == null) {
            errors.add("Chess participation is required for every participant.");
        }

        if (draft.broughtRice() == null) {
            errors.add("Brought rice is required for every participant.");
        }

        if (draft.sex() == Sex.MALE) {
            if (draft.basketball() == null) {
                errors.add("Basketball participation is required for male participants.");
            }
            if (draft.volleyball() != null) {
                errors.add("Volleyball must be empty for male participants.");
            }
        } else if (draft.sex() == Sex.FEMALE) {
            if (draft.volleyball() == null) {
                errors.add("Volleyball participation is required for female participants.");
            }
            if (draft.basketball() != null) {
                errors.add("Basketball must be empty for female participants.");
            }
        }

        return errors;
    }

    public ParticipantDraft normalize(ParticipantDraft draft) {
        Boolean basketball = draft.sex() == Sex.MALE ? draft.basketball() : null;
        Boolean volleyball = draft.sex() == Sex.FEMALE ? draft.volleyball() : null;
        return new ParticipantDraft(
                draft.fullName() == null ? null : draft.fullName().trim(),
                draft.age(),
                draft.sex(),
                draft.contactNumber() == null ? null : draft.contactNumber().trim(),
                basketball,
                volleyball,
                draft.chess(),
                draft.broughtRice(),
                draft.teamId()
        );
    }
}
