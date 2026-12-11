package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static domain.piece.PieceColor.BLACK;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class EndOfGameIntegrationTest {
    private Turn turn;

    @BeforeEach
    public void setUp() {
        Board board = Board.createStandard();
        turn = new Turn(board, new PieceSelection(board));
    }

    @Test
    public void foolsMate_blackWinsByCheckmate() {
        playFoolsMate();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(EndReason.CHECKMATE, result.getReason());
        assertEquals(BLACK, result.getWinner().orElseThrow());
    }

    private void playFoolsMate() {
        play("f2", "f3");
        play("e7", "e5");
        play("g2", "g4");
        play("d8", "h4");
    }

    private void play(String from, String to) {
        turn.click(square(from));
        turn.click(square(to));
    }

    private static Position square(String name) {
        int column = name.charAt(0) - 'a';
        int row = '8' - name.charAt(1);
        return new Position(row, column);
    }
}
