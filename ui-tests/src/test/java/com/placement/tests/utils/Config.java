package com.placement.tests.utils;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvEntry;

import java.util.HashMap;
import java.util.Map;

/**
 * All test settings come from .env files (dotenv-java), so switching between the local and the
 * deployed site is one line: TEST_ENV=local or TEST_ENV=deployed in ui-tests/.env.
 *
 * Files are read from the ui-tests folder (the working directory in Maven and Eclipse):
 *   .env              -> TEST_ENV and any shared values
 *   .env.<TEST_ENV>   -> BASE_URL, users, DB settings for that environment
 *
 * Lookup order for a key (first one found wins):
 *   1. -DKEY=value          (JVM system property, e.g. mvn test -DBROWSER=firefox)
 *   2. real environment variable (CI pipelines, Eclipse run configuration)
 *   3. .env.<TEST_ENV>
 *   4. .env
 */
public final class Config {

    private static final Map<String, String> FILE_VALUES = new HashMap<>();
    private static final String ENV_NAME;

    static {
        Dotenv base = Dotenv.configure().filename(".env").ignoreIfMissing().load();
        base.entries(Dotenv.Filter.DECLARED_IN_ENV_FILE).forEach(e -> FILE_VALUES.put(e.getKey(), e.getValue()));

        String chosen = System.getProperty("TEST_ENV", System.getenv("TEST_ENV"));
        ENV_NAME = chosen != null ? chosen : FILE_VALUES.getOrDefault("TEST_ENV", "local");

        Dotenv profile = Dotenv.configure().filename(".env." + ENV_NAME).ignoreIfMissing().load();
        for (DotenvEntry e : profile.entries(Dotenv.Filter.DECLARED_IN_ENV_FILE)) {
            FILE_VALUES.put(e.getKey(), e.getValue());   // profile values override .env
        }
    }

    private Config() { }

    /** The value for a key, or null if it is not set anywhere. */
    public static String find(String key) {
        String value = System.getProperty(key);
        if (value == null) value = System.getenv(key);
        if (value == null) value = FILE_VALUES.get(key);
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** The value for a required key; fails with a clear message when it is missing. */
    public static String get(String key) {
        String value = find(key);
        if (value == null) {
            throw new IllegalStateException(key + " is not set. Add it to ui-tests/.env." + ENV_NAME
                    + " (see .env.example)");
        }
        return value;
    }

    public static String get(String key, String defaultValue) {
        String value = find(key);
        return value == null ? defaultValue : value;
    }

    public static String envName() { return ENV_NAME; }

    public static String baseUrl() {
        String url = get("BASE_URL");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static int timeout() { return Integer.parseInt(get("TIMEOUT", "10")); }

    public static String browser() { return get("BROWSER", "chrome"); }

    public static boolean headless() { return Boolean.parseBoolean(get("HEADLESS", "false")); }
}
