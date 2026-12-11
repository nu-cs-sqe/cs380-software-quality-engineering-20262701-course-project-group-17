package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BoardCopyTest {
    @Test
    public void copy_standardBoard_hasSamePieceOnEverySquare() {
        Board original = Board.createStandard();

        Board copy = original.copy();

        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                assertEquals(original.getPiece(position), copy.getPiece(position));
            }
        }
    }

    @Test
    public void copy_moveOnCopy_leavesOriginalUnchanged() {
        Board original = Board.createStandard();
        Board copy = original.copy();

        copy.movePiece(new Position(6, 4), new Position(4, 4));

        assertTrue(original.getPiece(new Position(6, 4)).isPresent());
        assertTrue(original.isEmpty(new Position(4, 4)));
    }

    @Test
    public void copy_moveOnOriginal_leavesCopyUnchanged() {
        Board original = Board.createStandard();
        Board copy = original.copy();

        original.movePiece(new Position(6, 4), new Position(4, 4));

        assertTrue(copy.getPiece(new Position(6, 4)).isPresent());
        assertTrue(copy.isEmpty(new Position(4, 4)));
    }
}
