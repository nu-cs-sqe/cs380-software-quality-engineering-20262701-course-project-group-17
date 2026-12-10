package language;

import java.util.List;
import java.util.Locale;

public final class Languages {
    private final List<Locale> supported;

    public Languages(List<Locale> supported) {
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
}
