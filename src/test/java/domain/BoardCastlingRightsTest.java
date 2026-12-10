package domain;

import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import static domain.CastlingSide.KING_SIDE;
import static domain.CastlingSide.QUEEN_SIDE;
import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.BISHOP;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.PAWN;
import static domain.piece.PieceType.QUEEN;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.*;

public class BoardCastlingRightsTest {
    @Test
    public void hasCastlingRight_newBoardWhiteKingSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardWhiteQueenSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardBlackKingSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
    }

    @Test
    public void hasCastlingRight_newBoardBlackQueenSide_returnsTrue() {
        Board board = new Board();

        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void hasCastlingRight_nullColor_throwsNullPointerException() {
        Board board = new Board();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.hasCastlingRight(null, KING_SIDE));

        assertEquals("color must not be null", exception.getMessage());
    }

    @Test
    public void hasCastlingRight_nullSide_throwsNullPointerException() {
        Board board = new Board();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.hasCastlingRight(WHITE, null));

        assertEquals("side must not be null", exception.getMessage());
    }

    @Test
    public void movePiece_whiteKingAwayAndBack_revokesBothRights() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));

        board.movePiece(at(7, 4), at(6, 4));
        board.movePiece(at(6, 4), at(7, 4));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_blackKingAwayAndBack_revokesBothRights() {
        Board board = new Board();
        board.placePiece(at(0, 4), new Piece(KING, BLACK));

        board.movePiece(at(0, 4), at(1, 4));
        board.movePiece(at(1, 4), at(0, 4));

        assertFalse(board.hasCastlingRight(BLACK, KING_SIDE));
        assertFalse(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void movePiece_whiteKingRookAwayAndBack_revokesOnlyKingSide() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        board.movePiece(at(7, 7), at(6, 7));
        board.movePiece(at(6, 7), at(7, 7));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_whiteQueenRookAwayAndBack_revokesOnlyQueenSide() {
        Board board = new Board();
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));

        board.movePiece(at(7, 0), at(6, 0));
        board.movePiece(at(6, 0), at(7, 0));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_blackKingRookAwayAndBack_revokesOnlyKingSide() {
        Board board = new Board();
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));

        board.movePiece(at(0, 7), at(1, 7));
        board.movePiece(at(1, 7), at(0, 7));

        assertFalse(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void movePiece_blackQueenRookAwayAndBack_revokesOnlyQueenSide() {
        Board board = new Board();
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));

        board.movePiece(at(0, 0), at(1, 0));
        board.movePiece(at(1, 0), at(0, 0));

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertFalse(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void movePiece_unrelatedWhitePawn_keepsWhiteRights() {
        Board board = new Board();
        board.placePiece(at(6, 4), new Piece(PAWN, WHITE));

        board.movePiece(at(6, 4), at(4, 4));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_unrelatedBlackPawn_keepsBlackRights() {
        Board board = new Board();
        board.placePiece(at(1, 4), new Piece(PAWN, BLACK));

        board.movePiece(at(1, 4), at(3, 4));

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void movePiece_capturesWhiteKingRook_revokesKingSide() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 6), new Piece(BISHOP, BLACK));

        board.movePiece(at(6, 6), at(7, 7));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_capturesWhiteQueenRook_revokesQueenSide() {
        Board board = new Board();
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 1), new Piece(BISHOP, BLACK));

        board.movePiece(at(6, 1), at(7, 0));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_capturesBlackKingRook_revokesKingSide() {
        Board board = new Board();
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));
        board.placePiece(at(1, 6), new Piece(BISHOP, WHITE));

        board.movePiece(at(1, 6), at(0, 7));

        assertFalse(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void movePiece_capturesBlackQueenRook_revokesQueenSide() {
        Board board = new Board();
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));
        board.placePiece(at(1, 1), new Piece(BISHOP, WHITE));

        board.movePiece(at(1, 1), at(0, 0));

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertFalse(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void placePiece_afterHomeRookCapture_doesNotRestoreRight() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(6, 6), new Piece(BISHOP, BLACK));
        board.movePiece(at(6, 6), at(7, 7));

        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void removePiece_whiteKingRook_revokesKingSide() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        board.removePiece(at(7, 7));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void removePiece_whiteQueenRook_revokesQueenSide() {
        Board board = new Board();
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));

        board.removePiece(at(7, 0));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void removePiece_blackKingRook_revokesKingSide() {
        Board board = new Board();
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));

        board.removePiece(at(0, 7));

        assertFalse(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void removePiece_blackQueenRook_revokesQueenSide() {
        Board board = new Board();
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));

        board.removePiece(at(0, 0));

        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertFalse(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void removePiece_emptyHomeSquare_keepsRights() {
        Board board = new Board();

        board.removePiece(at(7, 7));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void removePiece_homeKing_revokesBothRights() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));

        board.removePiece(at(7, 4));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void movePiece_rejectedKingMove_keepsRights() {
        Board board = new Board();
        board.placePiece(at(6, 0), new Piece(PAWN, WHITE));
        board.movePiece(at(6, 0), at(5, 0));
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(6, 4), new Piece(QUEEN, WHITE));

        assertThrows(IllegalArgumentException.class,
                () -> board.movePiece(at(7, 4), at(6, 4)));

        Move lastMove = board.getLastMove().orElseThrow();
        assertEquals(at(6, 0), lastMove.getFrom());
        assertEquals(at(5, 0), lastMove.getTo());
        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void copy_mixedCastlingRights_keepsAllRights() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.movePiece(at(7, 7), at(6, 7));
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.movePiece(at(0, 4), at(1, 4));

        Board copy = board.copy();

        assertFalse(copy.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(copy.hasCastlingRight(WHITE, QUEEN_SIDE));
        assertFalse(copy.hasCastlingRight(BLACK, KING_SIDE));
        assertFalse(copy.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void copy_moveOnCopy_leavesOriginalRightsUnchanged() {
        Board original = new Board();
        original.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        Board copy = original.copy();

        copy.movePiece(at(7, 7), at(6, 7));

        assertTrue(original.hasCastlingRight(WHITE, KING_SIDE));
        assertFalse(copy.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void copy_moveOnOriginal_leavesCopyRightsUnchanged() {
        Board original = new Board();
        original.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        Board copy = original.copy();

        original.movePiece(at(7, 7), at(6, 7));

        assertFalse(original.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(copy.hasCastlingRight(WHITE, KING_SIDE));
    }

    @Test
    public void movePiece_offHomeRook_keepsRights() {
        Board board = new Board();
        board.placePiece(at(4, 4), new Piece(ROOK, WHITE));

        board.movePiece(at(4, 4), at(4, 5));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
    }

    @Test
    public void removePiece_wrongColorHomeRook_keepsRights() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, BLACK));

        board.removePiece(at(7, 7));

        assertTrue(board.hasCastlingRight(WHITE, KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, QUEEN_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, KING_SIDE));
        assertTrue(board.hasCastlingRight(BLACK, QUEEN_SIDE));
    }

    @Test
    public void placePiece_afterHomeRookRemoval_doesNotRestoreRight() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.removePiece(at(7, 7));

        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertFalse(board.hasCastlingRight(WHITE, KING_SIDE));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
