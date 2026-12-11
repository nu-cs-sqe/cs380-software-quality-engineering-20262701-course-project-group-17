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
    public void fromResource_listWithANewLanguage_supportsItInFileOrder() {
        Languages languages = Languages.fromResource("/languages-with-french.txt");

        assertEquals(List.of(ENGLISH, CHINESE, FRENCH), languages.getSupported());
    }

    @Test
    public void fromResource_emptyList_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Languages.fromResource("/languages-empty.txt"));

        assertEquals("supported must contain at least one locale", exception.getMessage());
    }

    @Test
    public void fromResource_missingList_throwsIllegalStateException() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> Languages.fromResource("/no-such-list.txt"));

        assertEquals("language list not found: /no-such-list.txt", exception.getMessage());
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

    @Test
    public void constructor_oneLocale_isTheDefault() {
        Languages languages = new Languages(List.of(CHINESE));

        assertEquals(List.of(CHINESE), languages.getSupported());
        assertEquals(CHINESE, languages.getDefault());
    }

    @Test
    public void getSupported_afterChangingSourceList_isUnchangedAndReadOnly() {
        List<Locale> source = new ArrayList<>(List.of(ENGLISH, CHINESE));
        Languages languages = new Languages(source);

        source.add(FRENCH);

        assertEquals(List.of(ENGLISH, CHINESE), languages.getSupported());
        assertThrows(UnsupportedOperationException.class, () -> languages.getSupported().add(FRENCH));
    }

    @Test
    public void resolve_supportedLocale_returnsIt() {
        assertEquals(ENGLISH, Languages.standard().resolve(ENGLISH));
    }

    @Test
    public void resolve_secondSupportedLocale_returnsIt() {
        assertEquals(CHINESE, Languages.standard().resolve(CHINESE));
    }

    @Test
    public void resolve_sameLanguageWithRegion_returnsSupportedLocale() {
        assertEquals(CHINESE, Languages.standard().resolve(SIMPLIFIED_CHINESE));
    }

    @Test
    public void resolve_unsupportedLocale_fallsBackToDefault() {
        assertEquals(ENGLISH, Languages.standard().resolve(FRENCH));
    }

    @Test
    public void resolve_rootLocale_fallsBackToDefault() {
        assertEquals(ENGLISH, Languages.standard().resolve(ROOT));
    }

    @Test
    public void resolve_nullLocale_throwsNullPointerException() {
        Languages languages = Languages.standard();

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> languages.resolve(null));

        assertEquals("locale must not be null", exception.getMessage());
    }

    @Test
    public void messagesFor_english_loadsEnglishMessages() {
        ResourceBundle messages = Languages.standard().messagesFor(ENGLISH);

        assertEquals("Chess", messages.getString("welcome.title"));
    }

    @Test
    public void messagesFor_chinese_loadsChineseMessages() {
        ResourceBundle messages = Languages.standard().messagesFor(CHINESE);

        assertEquals("国际象棋", messages.getString("welcome.title"));
    }

    @Test
    public void messagesFor_unsupportedLocaleOnChineseComputer_loadsEnglishMessages() {
        Locale computerLocale = Locale.getDefault();
        Locale.setDefault(CHINESE);
        try {
            ResourceBundle messages = Languages.standard().messagesFor(FRENCH);

            assertEquals("Chess", messages.getString("welcome.title"));
        } finally {
            Locale.setDefault(computerLocale);
        }
    }

    @Test
    public void displayName_supportedLocales_namesEachInItsOwnLanguage() {
        Languages languages = Languages.standard();

        assertEquals("English", languages.displayName(ENGLISH));
        assertEquals("中文", languages.displayName(CHINESE));
    }

    @Test
    public void displayName_unsupportedLocale_namesTheDefault() {
        assertEquals("English", Languages.standard().displayName(FRENCH));
    }
}
