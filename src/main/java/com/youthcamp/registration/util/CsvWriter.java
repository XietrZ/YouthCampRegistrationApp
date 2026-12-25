package com.youthcamp.registration.util;

import com.youthcamp.registration.model.Participant;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CsvWriter {

    private CsvWriter() {
    }

    public static void writeParticipants(Path destination, List<Participant> participants) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("Participant ID,Full Name,Age,Sex,Contact Number,Basketball,Volleyball,Chess,Brought Rice,Registration Date,Team\n");
        for (Participant participant : participants) {
            builder.append(escape(participant.participantId())).append(',')
                    .append(escape(participant.fullName())).append(',')
                    .append(participant.age()).append(',')
                    .append(escape(participant.sex().displayName())).append(',')
                    .append(escape(participant.contactNumber())).append(',')
                    .append(escape(csvSport(participant.basketball()))).append(',')
                    .append(escape(csvSport(participant.volleyball()))).append(',')
                    .append(escape(csvSport(participant.chess()))).append(',')
                    .append(escape(csvSport(participant.broughtRice()))).append(',')
                    .append(participant.registrationDate()).append(',')
                    .append(escape(participant.teamName() == null ? "" : participant.teamName()))
                    .append('\n');
        }
        Files.writeString(destination, builder.toString(), StandardCharsets.UTF_8);
    }

    static String csvSport(Boolean value) {
        if (value == null) {
            return "";
        }
        return value ? "Yes" : "No";
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escaped = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escaped + "\"" : escaped;
    }
}
