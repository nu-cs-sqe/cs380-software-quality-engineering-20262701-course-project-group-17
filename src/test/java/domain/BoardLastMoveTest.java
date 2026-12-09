package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BoardLastMoveTest {
    @Test
    public void getLastMove_noMoves_isEmpty() {
        assertTrue(Board.createStandard().getLastMove().isEmpty());
    }

    @Test
    public void getLastMove_afterOneMove_returnsIt() {
        Board board = Board.createStandard();

        board.movePiece(at(6, 4), at(4, 4));

        assertLastMove(board, at(6, 4), at(4, 4));
    }

    private static void assertLastMove(Board board, Position from, Position to) {
        Move lastMove = board.getLastMove().orElseThrow();
        assertEquals(from, lastMove.getFrom());
        assertEquals(to, lastMove.getTo());
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
