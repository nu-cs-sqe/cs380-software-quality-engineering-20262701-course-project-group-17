package domain;

import org.junit.jupiter.api.Test;

import static domain.piece.PieceColor.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnMaterialTest {
    @Test
    public void getMaterialAdvantage_newGame_isEven() {
        Turn turn = newGame();

        assertEquals(0, turn.getMaterialAdvantage(WHITE));
        assertEquals(0, turn.getMaterialAdvantage(BLACK));
    }

    private static Turn newGame() {
        Board board = Board.createStandard();
        return new Turn(board, new PieceSelection(board));
    }
}
