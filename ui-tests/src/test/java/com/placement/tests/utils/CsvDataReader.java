package com.placement.tests.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a CSV test-data file from src/test/resources (Java file handling) for a DataProvider.
 * A cell like ${STUDENT_EMAIL} is replaced with that value from the .env files.
 */
public final class CsvDataReader {

    private CsvDataReader() { }

    /** Returns every data row (header skipped) as Object[][] for TestNG. */
    public static Object[][] read(String resource) {
        List<Object[]> rows = new ArrayList<>();
        InputStream in = CsvDataReader.class.getClassLoader().getResourceAsStream(resource);
        if (in == null) throw new IllegalArgumentException("Test data not found: " + resource);
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line = reader.readLine();   // header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] cells = line.split(",", -1);
                for (int i = 0; i < cells.length; i++) {
                    if (cells[i].startsWith("${") && cells[i].endsWith("}")) {
                        cells[i] = Config.get(cells[i].substring(2, cells[i].length() - 1));
                    }
                }
                rows.add(cells);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return rows.toArray(new Object[0][]);
    }
}
