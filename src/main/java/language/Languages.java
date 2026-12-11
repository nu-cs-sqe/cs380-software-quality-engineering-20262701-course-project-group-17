package language;

import java.io.*;
import java.nio.charset.*;
import java.util.*;
import java.util.stream.*;

public final class Languages {
    private static final String BUNDLE_NAME = "messages";
    private static final String NAME_KEY = "language.name";
    private static final String LANGUAGE_LIST = "/languages.txt";

    private final List<Locale> supported;

    public Languages(List<Locale> supported) {
        Objects.requireNonNull(supported, "supported must not be null");
        if (supported.isEmpty()) {
            throw new IllegalArgumentException("supported must contain at least one locale");
        }
        this.supported = List.copyOf(supported);
    }

    public static Languages standard() {
        return fromResource(LANGUAGE_LIST);
    }

    static Languages fromResource(String name) {
        InputStream list = Languages.class.getResourceAsStream(name);
        if (list == null) {
            throw new IllegalStateException("language list not found: " + name);
        }
        try (Scanner languageTags = new Scanner(list, StandardCharsets.UTF_8)) {
            return new Languages(languageTags.tokens()
                    .map(Locale::forLanguageTag)
                    .collect(Collectors.toList()));
        }
    }

    public List<Locale> getSupported() {
        return List.copyOf(supported);
    }

    public Locale getDefault() {
        return supported.get(0);
    }

    public Locale resolve(Locale locale) {
        Objects.requireNonNull(locale, "locale must not be null");
        return supported.stream()
                .filter(candidate -> candidate.getLanguage().equals(locale.getLanguage()))
                .findFirst()
                .orElse(getDefault());
    }

    public ResourceBundle messagesFor(Locale locale) {
        return ResourceBundle.getBundle(BUNDLE_NAME, resolve(locale));
    }

    public String displayName(Locale locale) {
        return messagesFor(locale).getString(NAME_KEY);
    }
}
