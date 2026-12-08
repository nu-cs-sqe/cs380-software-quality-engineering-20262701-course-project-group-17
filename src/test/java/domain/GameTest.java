package domain;

import org.junit.jupiter.api.Test;
import domain.piece.Piece;

import static domain.piece.PieceColor.*;
import static org.junit.jupiter.api.Assertions.*;
import static domain.piece.PieceType.KING;

public class GameTest {

    @Test
    public void constructor_distinctValidNames_assignsColorsAndWhiteStarts() {
        Game game = new Game("Alice", "Bob");

        Player whitePlayer = game.getWhitePlayer();
        Player blackPlayer = game.getBlackPlayer();

        assertEquals("Alice", whitePlayer.getName());
        assertEquals(WHITE, whitePlayer.getColor());
        assertEquals("Bob", blackPlayer.getName());
        assertEquals(BLACK, blackPlayer.getColor());
        assertSame(whitePlayer, game.getCurrentPlayer());
    }

    @Test
    public void constructor_singleCharacterPlayer1Name_storesName() {
        Game game = new Game("A", "Bob");

        assertEquals("A", game.getWhitePlayer().getName());
    }

    @Test
    public void constructor_singleCharacterPlayer2Name_storesName() {
        Game game = new Game("Alice", "B");

        assertEquals("B", game.getBlackPlayer().getName());
    }

    @Test
    public void constructor_thirtyCharacterPlayer1Name_storesName() {
        String name = "A".repeat(30);

        Game game = new Game(name, "Bob");

        assertEquals(name, game.getWhitePlayer().getName());
    }

    @Test
    public void constructor_thirtyCharacterPlayer2Name_storesName() {
        String name = "B".repeat(30);

        Game game = new Game("Alice", name);

        assertEquals(name, game.getBlackPlayer().getName());
    }

    @Test
    public void constructor_paddedThirtyCharacterPlayer1Name_trimsBeforeValidation() {
        String name = "A".repeat(30);

        Game game = new Game(" " + name + " ", "Bob");

        assertEquals(name, game.getWhitePlayer().getName());
    }

    @Test
    public void constructor_paddedThirtyCharacterPlayer2Name_trimsBeforeValidation() {
        String name = "B".repeat(30);

        Game game = new Game("Alice", " " + name + " ");

        assertEquals(name, game.getBlackPlayer().getName());
    }

    @Test
    public void constructor_player1NameLongerThanThirtyCharacters_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game("A".repeat(31), "Bob"));

        assertEquals("name must not exceed 30 characters", exception.getMessage());
    }

    @Test
    public void constructor_player2NameLongerThanThirtyCharacters_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game("Alice", "B".repeat(31)));

        assertEquals("name must not exceed 30 characters", exception.getMessage());
    }

    @Test
    public void constructor_emptyPlayer1Name_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game("", "Bob"));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_emptyPlayer2Name_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game("Alice", ""));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_whitespaceOnlyPlayer1Name_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game(" \t\n ", "Bob"));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_whitespaceOnlyPlayer2Name_throwsIllegalArgumentException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game("Alice", " \t\n "));

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    public void constructor_nullPlayer1Name_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Game(null, "Bob"));

        assertEquals("name must not be null", exception.getMessage());
    }

    @Test
    public void constructor_nullPlayer2Name_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new Game("Alice", null));

        assertEquals("name must not be null", exception.getMessage());
    }

    @Test
    public void constructor_sameNames_createsDistinctPlayers() {
        Game game = new Game("Alex", "Alex");

        Player whitePlayer = game.getWhitePlayer();
        Player blackPlayer = game.getBlackPlayer();

        assertNotSame(whitePlayer, blackPlayer);
        assertEquals("Alex", whitePlayer.getName());
        assertEquals(WHITE, whitePlayer.getColor());
        assertEquals("Alex", blackPlayer.getName());
        assertEquals(BLACK, blackPlayer.getColor());
    }

    private static void assertBoardsEqual(Board expected, Board actual) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                assertEquals(expected.getPiece(position), actual.getPiece(position));
            }
        }
    }

    @Test
    public void getBoard_newGame_returnsStandardBoard() {
        Game game = new Game("Alice", "Bob");

        Board board = game.getBoard();

        assertSame(board, game.getBoard());
        assertBoardsEqual(Board.createStandard(), board);
    }

    @Test
    public void constructor_twoGames_createsIndependentState() {
        Game first = new Game("Alice", "Bob");
        Game second = new Game("Alice", "Bob");
        Position middle = new Position(4, 4);

        assertNotSame(first.getBoard(), second.getBoard());
        assertNotSame(first.getWhitePlayer(), second.getWhitePlayer());
        assertNotSame(first.getBlackPlayer(), second.getBlackPlayer());

        first.getBoard().placePiece(middle, new Piece(KING, WHITE));

        assertFalse(first.getBoard().isEmpty(middle));
        assertTrue(second.getBoard().isEmpty(middle));
    }


}
