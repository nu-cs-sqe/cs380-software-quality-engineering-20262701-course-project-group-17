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
}
