package ui;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MessagesTest {
    private static final List<String> RESOURCE_FILES = List.of(
            "messages.properties",
            "messages_en.properties",
            "messages_zh.properties");

    @Test
    public void resourceFiles_allLocales_defineSameKeys() throws IOException {
        Set<String> expectedKeys = keysIn("messages.properties");

        assertAll(
                () -> assertEquals(expectedKeys, keysIn("messages_en.properties")),
                () -> assertEquals(expectedKeys, keysIn("messages_zh.properties")));
    }

    @Test
    public void resourceFiles_allLocales_defineOnlyNonBlankValues() throws IOException {
        for (String resourceName : RESOURCE_FILES) {
            Properties properties = propertiesIn(resourceName);
            for (String key : properties.stringPropertyNames()) {
                assertFalse(properties.getProperty(key).isBlank(),
                        () -> resourceName + " has blank value for " + key);
            }
        }
    }

    private static Set<String> keysIn(String resourceName) throws IOException {
        return propertiesIn(resourceName).stringPropertyNames();
    }

    private static Properties propertiesIn(String resourceName) throws IOException {
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
                open(resourceName), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }

    private static InputStream open(String resourceName) {
        return Objects.requireNonNull(
                MessagesTest.class.getClassLoader().getResourceAsStream(resourceName),
                "missing resource: " + resourceName);
    }
}
