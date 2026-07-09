package com.bstackdemo.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPERTIES =
            new Properties();


    static {

        try (InputStream input =
                     ConfigReader.class
                             .getClassLoader()
                             .getResourceAsStream(
                                     "config/config.properties"
                             )) {

            if (input == null) {

                throw new RuntimeException(
                        "config.properties file not found"
                );
            }

            PROPERTIES.load(input);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read config.properties",
                    e
            );
        }
    }


    private ConfigReader() {

    }


    public static String get(String key) {

        String value = PROPERTIES.getProperty(key);

        if (value == null) {

            throw new RuntimeException(
                    "Property not found: " + key
            );
        }

        return value.trim();
    }


    public static String get(
            String key,
            String defaultValue) {

        return PROPERTIES
                .getProperty(key, defaultValue)
                .trim();
    }


    public static String baseUrl() {

        return get("baseUrl");
    }


    public static int timeout() {

        return Integer.parseInt(
                get("timeout", "15")
        );
    }


    public static boolean headless() {

        return Boolean.parseBoolean(
                get("headless", "false")
        );
    }
}