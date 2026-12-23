package com.youthcamp.registration.service;

import com.youthcamp.registration.model.Participant;
import com.youthcamp.registration.util.CsvWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ExportService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExportService.class);

    public void exportParticipants(Path destination, List<Participant> participants) {
        try {
            CsvWriter.writeParticipants(destination, participants);
            LOGGER.info("Exported {} participants to {}", participants.size(), destination);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to export participants to CSV.", exception);
        }
    }
}
