package domain;

import org.junit.jupiter.api.Test;

import static domain.piece.PieceColor.*;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {

    @Test
    public void constructor_singleCharacterName_storesNameAndWhiteColor() {
        Player player = new Player("A", WHITE);

        assertEquals("A", player.getName());
        assertEquals(WHITE, player.getColor());
    }

    @Test
    public void constructor_thirtyCharacterName_storesName() {
        String name = "A".repeat(30);

        Player player = new Player(name, WHITE);

        assertEquals(name, player.getName());
        assertEquals(WHITE, player.getColor());
    }

    @Test
    public void constructor_nameLongerThanThirtyCharacters_throwsIllegalArgumentException() {
        String name = "A".repeat(31);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Player(name, WHITE));

        assertEquals("name must not exceed 30 characters", exception.getMessage());
    }

    @Test
    public void constructor_blackColor_storesBlackColor() {
        Player player = new Player("Alice", BLACK);

        assertEquals("Alice", player.getName());
        assertEquals(BLACK, player.getColor());
    }

    @Test
    public void constructor_surroundingWhitespace_trimsNameAndPreservesInternalSpace() {
        Player player = new Player("  Alice  Smith  ", WHITE);

        assertEquals("Alice  Smith", player.getName());
    }

    @Test
    public void constructor_emptyName_throwsIllegalArgumentException() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Player("", WHITE));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_whitespaceOnlyName_throwsIllegalArgumentException() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> new Player(" \t\n ", WHITE));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_nullName_throwsNullPointerException() {
        NullPointerException exception =
                assertThrows(NullPointerException.class, () -> new Player(null, WHITE));

        assertEquals("name must not be null", exception.getMessage());
    }

    @Test
    public void constructor_nullColor_throwsNullPointerException() {
        NullPointerException exception =
                assertThrows(NullPointerException.class, () -> new Player("Alice", null));

        assertEquals("color must not be null", exception.getMessage());
    }

    @Test
    public void constructor_thirtyCharacterNameWithSurroundingWhitespace_trimsBeforeLengthValidation() {
        String name = "A".repeat(30);

        Player player = new Player(" " + name + " ", WHITE);

        assertEquals(name, player.getName());
        assertEquals(WHITE, player.getColor());
    }
}
