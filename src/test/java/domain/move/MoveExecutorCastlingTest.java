package domain.move;

import domain.*;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class MoveExecutorCastlingTest {
    @Test
    public void execute_whiteKingside_movesKingAndRook() {
        assertCastle(WHITE, 7, 7);
    }

    private static void assertCastle(PieceColor color, int row, int rookColumn) {
        Board board = castleBoard(color, row, rookColumn);
        int direction = Integer.signum(rookColumn - 4);
        Position kingFrom = at(row, 4);
        Position kingTo = at(row, 4 + 2 * direction);
        Position rookTo = at(row, 4 + direction);

        MoveExecutor.execute(board, new Move(kingFrom, kingTo));

        assertEquals(Optional.of(new Piece(KING, color)), board.getPiece(kingTo));
        assertEquals(Optional.of(new Piece(ROOK, color)), board.getPiece(rookTo));
        assertTrue(board.isEmpty(kingFrom));
        assertTrue(board.isEmpty(at(row, rookColumn)));
    }

    private static Board castleBoard(PieceColor color, int row, int rookColumn) {
        Board board = new Board();
        board.placePiece(at(row, 4), new Piece(KING, color));
        board.placePiece(at(row, rookColumn), new Piece(ROOK, color));
        return board;
    }

    private static Position at(int row, int column) {
        return new Position(row, column);
    }
}
