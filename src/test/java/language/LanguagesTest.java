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
}
