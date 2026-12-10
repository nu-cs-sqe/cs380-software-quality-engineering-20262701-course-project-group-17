package domain;

import org.junit.jupiter.api.Test;

import static domain.CastlingSide.KING_SIDE;
import static domain.piece.PieceColor.WHITE;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardCastlingRightsTest {
    @Test
    public void hasCastlingRight_newBoardWhiteKingSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
    }
}
