package domain;

import org.junit.jupiter.api.Test;

import static domain.CastlingSide.KING_SIDE;
import static domain.CastlingSide.QUEEN_SIDE;
import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
