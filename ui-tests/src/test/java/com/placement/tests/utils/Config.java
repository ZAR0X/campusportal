package com.placement.tests.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads src/test/resources/config.properties. A -Dkey=value system property overrides a file value. */
public final class Config {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            PROPS.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Cannot read config.properties", e);
        }
    }

    private Config() { }

    public static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }

    public static int timeout() {
        return Integer.parseInt(get("timeout"));
    }

    public static String dbPassword() {
        String pw = System.getProperty("db.password", System.getenv("DB_PASSWORD"));
        if (pw == null) throw new IllegalStateException("Set the DB_PASSWORD environment variable");
        return pw;
    }
}
