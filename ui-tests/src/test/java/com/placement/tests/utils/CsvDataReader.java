package com.placement.tests.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Reads a CSV test-data file from src/test/resources (Java file handling) for a DataProvider. */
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
                if (!line.isBlank()) rows.add(line.split(",", -1));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return rows.toArray(new Object[0][]);
    }
}
