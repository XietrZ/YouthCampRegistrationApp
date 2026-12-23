package com.youthcamp.registration.service;

import com.youthcamp.registration.config.AppConstants;
import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.model.ParticipantDraft;
import com.youthcamp.registration.repository.ParticipantRepository;
import com.youthcamp.registration.validation.ParticipantValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ParticipantService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ParticipantService.class);

    private final ParticipantRepository participantRepository;
    private final ParticipantValidator validator;

    public ParticipantService(ParticipantRepository participantRepository, ParticipantValidator validator) {
        this.participantRepository = participantRepository;
        this.validator = validator;
    }

    public Participant register(ParticipantDraft draft) {
        validator.validate(draft);
        ParticipantDraft normalized = validator.normalize(draft);
        String participantId = nextParticipantId();
        Participant participant = new Participant(
                null,
                participantId,
                normalized.fullName(),
                normalized.age(),
                normalized.sex(),
                normalized.contactNumber(),
                normalized.basketball(),
                normalized.volleyball(),
                normalized.chess(),
                LocalDate.now()
        );
        Participant saved = participantRepository.insert(participant);
        LOGGER.info("Registered participant {}", saved.participantId());
        return saved;
    }

    public Participant update(long id, ParticipantDraft draft) {
        Participant existing = participantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
        validator.validate(draft);
        ParticipantDraft normalized = validator.normalize(draft);
        Participant updated = new Participant(
                existing.id(),
                existing.participantId(),
                normalized.fullName(),
                normalized.age(),
                normalized.sex(),
                normalized.contactNumber(),
                normalized.basketball(),
                normalized.volleyball(),
                normalized.chess(),
                existing.registrationDate()
        );
        Participant saved = participantRepository.update(updated);
        LOGGER.info("Updated participant {}", saved.participantId());
        return saved;
    }

    public void delete(long id) {
        Participant existing = participantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
        participantRepository.deleteById(id);
        LOGGER.info("Deleted participant {}", existing.participantId());
    }

    public List<Participant> findAll() {
        return participantRepository.findAll();
    }

    public List<Participant> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        return participantRepository.search(query.trim());
    }

    public Participant requireById(long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Participant was not found."));
    }

    String nextParticipantId() {
        int sequence = participantRepository.nextSequence();
        return AppConstants.PARTICIPANT_ID_PREFIX + String.format(Locale.ROOT, "%06d", sequence);
    }
}
