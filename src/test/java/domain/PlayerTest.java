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
}