package com.appium.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

/** The settings of one test run: config.properties, where a -D option on the command line wins. */
public record Config(Path app, String appiumUrl, String device, Duration timeout, String username, String password) {

    private static final String FILE = "/config.properties";

    public static Config load() {
        Properties file = readFile();
        return new Config(
                existingFile(required(file, "app")),
                optional(file, "appium.url"),
                optional(file, "device"),
                Duration.ofSeconds(Long.parseLong(required(file, "timeout.seconds"))),
                required(file, "username"),
                required(file, "password"));
    }

    private static String required(Properties file, String key) {
        String value = optional(file, key);
        if (value.isEmpty()) {
            throw new IllegalStateException("Setting '" + key + "' is missing in " + FILE);
        }
        return value;
    }

    private static String optional(Properties file, String key) {
        return System.getProperty(key, file.getProperty(key, "")).trim();
    }

    // Appium runs in another folder, so it needs the full path. A wrong path would only show up there as a long error.
    private static Path existingFile(String name) {
        Path path = Path.of(name).toAbsolutePath();
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("App not found: " + path);
        }
        return path;
    }

    private static Properties readFile() {
        Properties properties = new Properties();
        try (InputStream file = Config.class.getResourceAsStream(FILE)) {
            properties.load(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
        return properties;
    }
}
