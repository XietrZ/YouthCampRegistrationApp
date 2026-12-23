package com.youthcamp.registration.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvWriterTest {

    @Test
    void escapesCommasAndQuotes() {
        assertEquals("\"Dela Cruz, Juan\"", CsvWriter.escape("Dela Cruz, Juan"));
        assertEquals("\"He said \"\"Hi\"\"\"", CsvWriter.escape("He said \"Hi\""));
        assertEquals("", CsvWriter.csvSport(null));
        assertEquals("Yes", CsvWriter.csvSport(true));
        assertEquals("No", CsvWriter.csvSport(false));
    }
}
