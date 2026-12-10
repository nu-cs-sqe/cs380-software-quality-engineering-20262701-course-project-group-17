package domain.move;

import domain.Board;
import domain.Position;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.PAWN;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CastlingMovesAttackTest {
    private final CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

    @Test
    public void from_kingCurrentlyCheckedBySlider_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 4), new Piece(ROOK, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingSideTransitAttackedByKnight_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(5, 4), new Piece(KNIGHT, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingSideDestinationAttackedByPawn_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 7), new Piece(PAWN, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_queenSideTransitAttacked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 5), new Piece(KNIGHT, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_queenSideDestinationAttacked_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 1), new Piece(PAWN, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_rookSquareAttacked_keepsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_queenSideBFileAttacked_keepsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 1), new Piece(ROOK, BLACK));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_transitAttackedByEnemyKing_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 6), new Piece(KING, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_transitAttackerPinned_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 4), new Piece(ROOK, WHITE));
        board.placePiece(at(5, 4), new Piece(KNIGHT, BLACK));
        board.placePiece(at(0, 4), new Piece(KING, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
