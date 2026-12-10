package ui;

import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MessagesTest {
    @Test
    public void resourceFiles_allLocales_defineSameKeys() throws IOException {
        Set<String> expectedKeys = keysIn("messages.properties");

        assertAll(
                () -> assertEquals(expectedKeys, keysIn("messages_en.properties")),
                () -> assertEquals(expectedKeys, keysIn("messages_zh.properties")));
    }

    private static Set<String> keysIn(String resourceName) throws IOException {
        Properties properties = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
                open(resourceName), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties.stringPropertyNames();
    }

    private static InputStream open(String resourceName) {
        return Objects.requireNonNull(
                MessagesTest.class.getClassLoader().getResourceAsStream(resourceName),
                "missing resource: " + resourceName);
    }
}
