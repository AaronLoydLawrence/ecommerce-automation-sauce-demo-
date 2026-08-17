package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader — singleton utility to load and expose all
 * key/value pairs from src/test/resources/config.properties.
 *
 * Usage:  ConfigReader.get("url")
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final String CONFIG_PATH =
            "src/test/resources/config.properties";

    private static Properties properties;

    // Private constructor → enforce singleton pattern
    private ConfigReader() {}

    /**
     * Lazily loads the properties file on first access.
     */
    private static synchronized void load() {
        if (properties == null) {
            properties = new Properties();
            try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
                properties.load(fis);
                log.info("Configuration loaded from: {}", CONFIG_PATH);
            } catch (IOException e) {
                log.error("Failed to load config file: {}", CONFIG_PATH, e);
                throw new RuntimeException("Cannot load config.properties", e);
            }
        }
    }

    /**
     * Returns the value for the given key.
     *
     * @param key property key
     * @return string value
     * @throws RuntimeException if key is not found
     */
    public static String get(String key) {
        load();
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Property '" + key + "' not found in config.properties");
        }
        return value.trim();
    }

    /**
     * Returns the integer value for a key.
     */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /**
     * Returns the boolean value for a key.
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
