package domain;

import org.junit.jupiter.api.Test;

import static domain.CastlingSide.KING_SIDE;
import static domain.CastlingSide.QUEEN_SIDE;
import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.*;

public class BoardCastlingRightsTest {
    @Test
    public void hasCastlingRight_newBoardWhiteKingSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardWhiteQueenSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardBlackKingSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardBlackQueenSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void hasCastlingRight_nullColor_throwsNullPointerException() {
        Board board = new Board();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.hasCastlingRight(null, KING_SIDE));

        assertEquals("color must not be null", exception.getMessage());
    }

    @Test
    public void hasCastlingRight_nullSide_throwsNullPointerException() {
        Board board = new Board();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.hasCastlingRight(WHITE, null));

        assertEquals("side must not be null", exception.getMessage());
    }
}
