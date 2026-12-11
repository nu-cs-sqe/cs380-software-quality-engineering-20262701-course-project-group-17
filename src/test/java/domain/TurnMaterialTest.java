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

    @Test
    public void getMaterialAdvantage_afterWhiteCapturesPawn_whiteAheadByOne() {
        Turn turn = newGame();

        play(turn, at(6, 4), at(4, 4));
        play(turn, at(1, 3), at(3, 3));
        play(turn, at(4, 4), at(3, 3));

        assertEquals(1, turn.getMaterialAdvantage(WHITE));
        assertEquals(-1, turn.getMaterialAdvantage(BLACK));
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
