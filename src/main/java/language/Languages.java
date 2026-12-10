package language;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;

public final class Languages {
    private static final String BUNDLE_NAME = "messages";
    private static final String NAME_KEY = "language.name";

    private final List<Locale> supported;

    public Languages(List<Locale> supported) {
        Objects.requireNonNull(supported, "supported must not be null");
        if (supported.isEmpty()) {
            throw new IllegalArgumentException("supported must contain at least one locale");
        }
        this.supported = List.copyOf(supported);
    }

    public static Languages standard() {
        return new Languages(List.of(Locale.ENGLISH, Locale.CHINESE));
    }

    public List<Locale> getSupported() {
        return supported;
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
