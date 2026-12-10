package language;

import java.util.List;
import java.util.Locale;

public final class Languages {
    public Languages(List<Locale> supported) {
    }

    public static Languages standard() {
        return new Languages(List.of());
    }

    public List<Locale> getSupported() {
        return List.of();
    }

    public Locale getDefault() {
        return Locale.ROOT;
    }
}
