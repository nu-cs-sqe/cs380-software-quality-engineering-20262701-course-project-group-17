package domain.move;

import domain.Board;
import domain.Move;
import domain.Position;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MoveExecutorTest {
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, PieceColor.WHITE);

    @Test
    public void execute_toEmptySquare_movesAndCapturesNothing() {
        Board board = Board.createStandard();

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(6, 4), at(4, 4)));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(4, 4)));
        assertTrue(board.isEmpty(at(6, 4)));
        assertTrue(captured.isEmpty());
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
