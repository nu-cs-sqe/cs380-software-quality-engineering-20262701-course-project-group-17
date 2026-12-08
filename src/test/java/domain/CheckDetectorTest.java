package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class CheckDetectorTest {
    private final CheckDetector detector = new CheckDetector();

    @Test
    public void isInCheck_onlyFriendlyPieceAttacksKing_returnsFalse() {
        Board board = boardWithKing(at(4, 4), WHITE);
        place(board, at(2, 3), piece(KNIGHT, WHITE));

        assertFalse(detector.isInCheck(board, WHITE));
    }

    @Test
    public void isInCheck_rookLineClearOrBlocked_stopsAtFirstOccupiedSquare() {
        Board clear = rookLineBoard();
        place(clear, at(7, 6), piece(KNIGHT, BLACK));
        Board blackBlocker = rookLineBoard();
        place(blackBlocker, at(0, 4), piece(KNIGHT, BLACK));
        Board whiteBlocker = rookLineBoard();
        place(whiteBlocker, at(0, 4), piece(KNIGHT, WHITE));

        assertTrue(detector.isInCheck(clear, WHITE));
        assertFalse(detector.isInCheck(blackBlocker, WHITE));
        assertFalse(detector.isInCheck(whiteBlocker, WHITE));
    }

    @Test
    public void isInCheck_enemyBishopConnectsOppositeCorners_returnsTrue() {
        Board board = boardWithKing(at(0, 0), BLACK);
        place(board, at(7, 7), piece(BISHOP, WHITE));

        assertTrue(detector.isInCheck(board, BLACK));
    }

    @Test
    public void isInCheck_enemyQueenAttacksKing_reportsCheckWithoutChangingBoard() {
        Board board = boardWithKing(at(3, 7), WHITE);
        place(board, at(3, 0), piece(QUEEN, BLACK));
        List<Optional<Piece>> before = snapshot(board);

        assertTrue(detector.isInCheck(board, WHITE));
        assertEquals(before, snapshot(board));
    }

    @Test
    public void isInCheck_enemyKnightPinnedToOwnKing_returnsTrue() {
        Board board = boardWithKing(at(3, 4), WHITE);
        place(board, at(1, 3), piece(KNIGHT, BLACK));
        place(board, at(0, 3), piece(KING, BLACK));
        place(board, at(7, 3), piece(ROOK, WHITE));

        assertTrue(detector.isInCheck(board, WHITE));
    }

    @Test
    public void isInCheck_pawnPositions_useForwardDiagonalAttackPattern() {
        Board whiteChecked = boardWithKing(at(4, 4), WHITE);
        place(whiteChecked, at(3, 3), piece(PAWN, BLACK));
        Board blackChecked = boardWithKing(at(3, 5), BLACK);
        place(blackChecked, at(4, 4), piece(PAWN, WHITE));
        Board directlyAhead = boardWithKing(at(4, 4), WHITE);
        place(directlyAhead, at(3, 4), piece(PAWN, BLACK));

        assertTrue(detector.isInCheck(whiteChecked, WHITE));
        assertTrue(detector.isInCheck(blackChecked, BLACK));
        assertFalse(detector.isInCheck(directlyAhead, WHITE));
    }

    @Test
    public void isInCheck_enemyKingIsAdjacent_returnsTrue() {
        Board board = boardWithKing(at(4, 4), WHITE);
        place(board, at(3, 3), piece(KING, BLACK));

        assertTrue(detector.isInCheck(board, WHITE));
    }

    @Test
    public void isInCheck_nullBoard_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> detector.isInCheck(null, WHITE));

        assertEquals("board must not be null", exception.getMessage());
    }

    @Test
    public void isInCheck_nullKingColor_throwsNullPointerException() {
        Board board = boardWithKing(at(4, 4), WHITE);

        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> detector.isInCheck(board, null));
        assertEquals("kingColor must not be null", exception.getMessage());
    }

    @Test
    public void isInCheck_noKingOfRequestedColor_throwsIllegalArgumentException() {
        Board board = new Board();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> detector.isInCheck(board, WHITE));
        assertEquals("board must contain exactly one WHITE king", exception.getMessage());
    }

    @Test
    public void isInCheck_multipleKingsOfRequestedColor_throwsIllegalArgumentException() {
        Board board = boardWithKing(at(4, 4), WHITE);
        place(board, at(5, 5), piece(KING, WHITE));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> detector.isInCheck(board, WHITE));
        assertEquals("board must contain exactly one WHITE king", exception.getMessage());
    }

    private static Board rookLineBoard() {
        Board board = boardWithKing(at(0, 0), WHITE);
        place(board, at(0, 7), piece(ROOK, BLACK));
        return board;
    }

    private static Board boardWithKing(Position position, PieceColor color) {
        Board board = new Board();
        place(board, position, piece(KING, color));
        return board;
    }

    private static List<Optional<Piece>> snapshot(Board board) {
        List<Optional<Piece>> pieces = new ArrayList<>();
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                pieces.add(board.getPiece(at(row, col)));
            }
        }
        return List.copyOf(pieces);
    }

    private static void place(Board board, Position position, Piece piece) {
        board.placePiece(position, piece);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    private static Piece piece(PieceType type, PieceColor color) {
        return new Piece(type, color);
    }
}
