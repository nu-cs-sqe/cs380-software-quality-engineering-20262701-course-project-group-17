package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class SafeMovesTest {
    private final SafeMoves safeMoves = new SafeMoves(new PieceMoves()::from);

    @Test
    public void constructor_nullCandidates_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new SafeMoves(null));

        assertEquals("candidates must not be null", exception.getMessage());
    }

    @Test
    public void from_kingNotThreatened_keepsEveryCandidate() {
        Board board = Board.createStandard();

        assertEquals(Set.of(at(5, 4), at(4, 4)), safeMoves.from(board, at(6, 4)));
    }

    @Test
    public void from_pinnedWhiteRook_staysOnPinLine() {
        Board board = whiteRookPinnedOnFile();

        assertEquals(Set.of(at(5, 4), at(4, 4), at(3, 4), at(2, 4), at(1, 4), at(0, 4)),
                safeMoves.from(board, at(6, 4)));
    }

    @Test
    public void from_pinnedBlackRook_staysOnPinLine() {
        Board board = new Board();
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.placePiece(at(1, 4), new Piece(ROOK, BLACK));
        board.placePiece(at(7, 4), new Piece(QUEEN, WHITE));

        assertEquals(Set.of(at(2, 4), at(3, 4), at(4, 4), at(5, 4), at(6, 4), at(7, 4)),
                safeMoves.from(board, at(1, 4)));
    }

    @Test
    public void from_kingBesideAttackedFile_cannotStepIntoCheck() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(0, 3), new Piece(ROOK, BLACK));

        assertEquals(Set.of(at(6, 4), at(6, 5), at(7, 5)), safeMoves.from(board, at(7, 4)));
    }

    @Test
    public void from_inCheck_onlyCaptureOrBlockRemains() {
        Board board = new Board();
        board.placePiece(at(7, 0), new Piece(KING, WHITE));
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));
        board.placePiece(at(2, 1), new Piece(KNIGHT, WHITE));

        assertEquals(Set.of(at(0, 0), at(4, 0)), safeMoves.from(board, at(2, 1)));
    }

    @Test
    public void from_checkerIsProtected_kingCannotCaptureIt() {
        Board board = kingCheckedByQueen();
        board.placePiece(at(0, 5), new Piece(ROOK, BLACK));

        assertEquals(Set.of(at(7, 3)), safeMoves.from(board, at(7, 4)));
    }

    @Test
    public void from_checkerIsUnprotected_kingCanCaptureIt() {
        Board board = kingCheckedByQueen();

        assertEquals(Set.of(at(7, 3), at(6, 5)), safeMoves.from(board, at(7, 4)));
    }

    @Test
    public void from_anyPosition_leavesBoardUnchanged() {
        Board board = whiteRookPinnedOnFile();
        Board before = board.copy();

        safeMoves.from(board, at(6, 4));

        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                assertEquals(before.getPiece(at(row, col)), board.getPiece(at(row, col)));
            }
        }
    }

    @Test
    public void from_emptySquare_throwsIllegalArgumentException() {
        Board board = Board.createStandard();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> safeMoves.from(board, at(4, 4)));

        assertEquals("position must hold a piece", exception.getMessage());
    }

    @Test
    public void from_nullArgument_throwsNullPointerException() {
        Board board = Board.createStandard();

        NullPointerException nullBoard = assertThrows(NullPointerException.class,
                () -> safeMoves.from(null, at(6, 4)));
        NullPointerException nullPosition = assertThrows(NullPointerException.class,
                () -> safeMoves.from(board, null));

        assertEquals("board must not be null", nullBoard.getMessage());
        assertEquals("position must not be null", nullPosition.getMessage());
    }

    @Test
    public void from_enPassantExposesKing_isRemoved() {
        Board board = enPassantOnKingsRow();
        board.placePiece(at(3, 7), new Piece(ROOK, BLACK));

        assertEquals(Set.of(at(2, 4)), safeMoves.from(board, at(3, 4)));
    }

    @Test
    public void from_enPassantKeepsKingSafe_isKept() {
        Board board = enPassantOnKingsRow();

        assertEquals(Set.of(at(2, 4), at(2, 3)), safeMoves.from(board, at(3, 4)));
    }

    private static Board enPassantOnKingsRow() {
        Board board = new Board();
        board.placePiece(at(3, 0), new Piece(KING, WHITE));
        board.placePiece(at(3, 4), new Piece(PAWN, WHITE));
        board.placePiece(at(1, 3), new Piece(PAWN, BLACK));
        board.movePiece(at(1, 3), at(3, 3));
        return board;
    }

    private static Board kingCheckedByQueen() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(6, 5), new Piece(QUEEN, BLACK));
        return board;
    }

    private static Board whiteRookPinnedOnFile() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(6, 4), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 4), new Piece(ROOK, BLACK));
        return board;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
