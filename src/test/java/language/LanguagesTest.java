package language;

import org.junit.jupiter.api.Test;

import java.util.*;

import static java.util.Locale.*;
import static org.junit.jupiter.api.Assertions.*;

public class LanguagesTest {
    @Test
    public void standard_supportedLanguages_englishFirstThenChinese() {
        Languages languages = Languages.standard();

        assertEquals(List.of(ENGLISH, CHINESE), languages.getSupported());
        assertEquals(ENGLISH, languages.getDefault());
    }

    @Test
    public void constructor_nullList_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Languages(null));

        assertEquals("supported must not be null", exception.getMessage());
    }

    @Test
    public void constructor_emptyList_throwsIllegalArgumentException() {
        List<Locale> none = List.of();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Languages(none));

        assertEquals("supported must contain at least one locale", exception.getMessage());
    }
}
