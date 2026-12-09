package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BoardLastMoveTest {
    @Test
    public void getLastMove_noMoves_isEmpty() {
        assertTrue(Board.createStandard().getLastMove().isEmpty());
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
