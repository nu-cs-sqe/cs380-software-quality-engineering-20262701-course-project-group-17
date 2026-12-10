package domain.move;

import domain.Board;
import domain.Position;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class CastlingMovesPathTest {
    private final CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

    @Test
    public void from_kingSideFFileBlocked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 5), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingSideGFileBlocked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 6), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_queenSideBFileBlocked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 1), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_queenSideCFileBlocked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 2), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_queenSideDFileBlocked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 3), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
