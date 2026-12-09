package domain.move;

import domain.Board;
import domain.Position;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PieceMovesEnPassantTest {
    private final PieceMoves pieceMoves = new PieceMoves();

    @Test
    public void from_pawnBesideDoubleStep_includesEnPassantSquare() {
        Board board = blackPawnJustDoubleStepped(new Piece(PieceType.PAWN, PieceColor.WHITE));

        assertEquals(Set.of(at(2, 4), at(2, 3)), pieceMoves.from(board, at(3, 4)));
    }

    private static Board blackPawnJustDoubleStepped(Piece pieceBeside) {
        Board board = new Board();
        board.placePiece(at(3, 4), pieceBeside);
        board.placePiece(at(1, 3), new Piece(PieceType.PAWN, PieceColor.BLACK));
        board.movePiece(at(1, 3), at(3, 3));
        return board;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
