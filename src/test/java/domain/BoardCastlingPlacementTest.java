package domain;

import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import static domain.CastlingSide.KING_SIDE;
import static domain.CastlingSide.QUEEN_SIDE;
import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.*;

public class BoardCastlingPlacementTest {
    @Test
    public void placePiece_overwritesHomeRook_revokesRight() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        board.placePiece(at(7, 7), new Piece(KNIGHT, BLACK));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void placePiece_afterHomeRookOverwrite_doesNotRestoreRight() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 7), new Piece(KNIGHT, BLACK));

        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void placePiece_overwritesHomeKing_revokesBothRights() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));

        board.placePiece(at(7, 4), new Piece(KNIGHT, BLACK));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void placePiece_afterHomeKingOverwrite_doesNotRestoreRights() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 4), new Piece(KNIGHT, BLACK));

        board.placePiece(at(7, 4), new Piece(KING, WHITE));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
