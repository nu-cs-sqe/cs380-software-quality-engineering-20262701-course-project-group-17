package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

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
