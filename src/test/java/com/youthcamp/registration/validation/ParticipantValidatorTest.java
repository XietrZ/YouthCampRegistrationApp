package com.youthcamp.registration.validation;

import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.model.Sex;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantValidatorTest {

    private final ParticipantValidator validator = new ParticipantValidator();

    @Test
    void acceptsValidMaleParticipant() {
        ParticipantDraft draft = new ParticipantDraft("Juan Dela Cruz", 14, Sex.MALE, "09171234567", true, null, false);
        assertDoesNotThrow(() -> validator.validate(draft));
    }

    @Test
    void acceptsValidFemaleParticipant() {
        ParticipantDraft draft = new ParticipantDraft("Maria Santos", 13, Sex.FEMALE, "09181234567", null, true, true);
        assertDoesNotThrow(() -> validator.validate(draft));
    }

    @Test
    void rejectsMaleWithVolleyballValue() {
        ParticipantDraft draft = new ParticipantDraft("Juan Dela Cruz", 14, Sex.MALE, "09171234567", true, false, true);
        ValidationException exception = assertThrows(ValidationException.class, () -> validator.validate(draft));
        assertTrue(exception.errors().stream().anyMatch(error -> error.contains("Volleyball")));
    }

    @Test
    void rejectsFemaleWithBasketballValue() {
        ParticipantDraft draft = new ParticipantDraft("Maria Santos", 13, Sex.FEMALE, "09181234567", true, true, true);
        ValidationException exception = assertThrows(ValidationException.class, () -> validator.validate(draft));
        assertTrue(exception.errors().stream().anyMatch(error -> error.contains("Basketball")));
    }

    @Test
    void requiresChessForEveryone() {
        ParticipantDraft draft = new ParticipantDraft("Juan Dela Cruz", 14, Sex.MALE, "09171234567", true, null, null);
        List<String> errors = validator.collectErrors(draft);
        assertTrue(errors.stream().anyMatch(error -> error.toLowerCase().contains("chess")));
    }

    @Test
    void requiresBroughtRiceForEveryone() {
        ParticipantDraft draft = new ParticipantDraft(
                "Juan Dela Cruz", 14, Sex.MALE, "09171234567", true, null, true, null, null);
        List<String> errors = validator.collectErrors(draft);
        assertTrue(errors.stream().anyMatch(error -> error.toLowerCase().contains("brought rice")));
    }

    @Test
    void normalizeClearsNonApplicableSports() {
        ParticipantDraft male = validator.normalize(
                new ParticipantDraft("Juan Dela Cruz", 14, Sex.MALE, "09171234567", true, true, false));
        assertTrue(male.basketball());
        assertTrue(male.volleyball() == null);

        ParticipantDraft female = validator.normalize(
                new ParticipantDraft("Maria Santos", 13, Sex.FEMALE, "09181234567", false, true, true));
        assertTrue(female.basketball() == null);
        assertTrue(female.volleyball());
    }

    @Test
    void rejectsBlankName() {
        ParticipantDraft draft = new ParticipantDraft(" ", 14, Sex.MALE, "09171234567", true, null, true);
        assertFalse(validator.collectErrors(draft).isEmpty());
    }
}
