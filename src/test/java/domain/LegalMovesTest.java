package domain;

import domain.move.PieceMoves;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LegalMovesTest {
    @Test
    public void hasAnyFor_noOwnPiece_returnsFalse() {
        LegalMoves legalMoves = (board, position) -> Set.of();

        assertFalse(legalMoves.hasAnyFor(new Board(), PieceColor.WHITE));
    }

    @Test
    public void hasAnyFor_oneOwnPieceHasMove_returnsTrue() {
        Board board = new Board();
        board.placePiece(new Position(4, 4), new Piece(PieceType.ROOK, PieceColor.WHITE));
        LegalMoves legalMoves = (actual, position) -> Set.of(new Position(3, 4));

        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
    }

    @Test
    public void hasAnyFor_ownPieceHasNoMove_returnsFalse() {
        Board board = new Board();
        board.placePiece(new Position(4, 4), new Piece(PieceType.ROOK, PieceColor.WHITE));
        LegalMoves legalMoves = (actual, position) -> Set.of();

        assertFalse(legalMoves.hasAnyFor(board, PieceColor.WHITE));
    }

    @Test
    public void hasAnyFor_emptySquares_doesNotQueryMoves() {
        LegalMoves legalMoves = (board, position) -> {
            throw new AssertionError("empty square must not be queried");
        };

        assertFalse(legalMoves.hasAnyFor(new Board(), PieceColor.WHITE));
    }

    @Test
    public void hasAnyFor_onlyOpponentHasMove_returnsFalse() {
        Board board = new Board();
        board.placePiece(new Position(4, 4), new Piece(PieceType.ROOK, PieceColor.BLACK));
        List<Position> queried = new ArrayList<>();
        LegalMoves legalMoves = (actual, position) -> {
            queried.add(position);
            return Set.of(new Position(3, 4));
        };

        assertFalse(legalMoves.hasAnyFor(board, PieceColor.WHITE));
        assertTrue(queried.isEmpty());
    }

    @Test
    public void hasAnyFor_laterOwnPieceHasMove_returnsTrue() {
        Board board = new Board();
        Position first = new Position(0, 0);
        Position later = new Position(7, 7);
        board.placePiece(first, new Piece(PieceType.ROOK, PieceColor.WHITE));
        board.placePiece(later, new Piece(PieceType.ROOK, PieceColor.WHITE));
        List<Position> queried = new ArrayList<>();
        LegalMoves legalMoves = (actual, position) -> {
            queried.add(position);
            return position.equals(later) ? Set.of(new Position(6, 7)) : Set.of();
        };

        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
        assertEquals(List.of(first, later), queried);
    }

    @Test
    public void hasAnyFor_bothColorsAtBoardEdges_findsMoves() {
        Board board = new Board();
        Position white = new Position(0, 0);
        Position black = new Position(7, 7);
        board.placePiece(white, new Piece(PieceType.ROOK, PieceColor.WHITE));
        board.placePiece(black, new Piece(PieceType.ROOK, PieceColor.BLACK));
        List<Position> queried = new ArrayList<>();
        LegalMoves legalMoves = (actual, position) -> {
            queried.add(position);
            return Set.of(new Position(0, 1));
        };

        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
        assertTrue(legalMoves.hasAnyFor(board, PieceColor.BLACK));
        assertEquals(List.of(white, black), queried);
    }

    @Test
    public void hasAnyFor_firstMoveFound_stopsScanning() {
        Board board = new Board();
        Position first = new Position(0, 0);
        board.placePiece(first, new Piece(PieceType.ROOK, PieceColor.WHITE));
        board.placePiece(new Position(0, 1), new Piece(PieceType.ROOK, PieceColor.WHITE));
        LegalMoves legalMoves = (actual, position) -> {
            if (!position.equals(first)) {
                throw new AssertionError("scan must stop after the first legal move");
            }
            return Set.of(new Position(1, 0));
        };

        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
    }

    @Test
    public void hasAnyFor_onlyEnPassantAvailable_leavesBoardUnchanged() {
        Board board = enPassantOnlyBoard();
        LegalMoves legalMoves = new SafeMoves(new PieceMoves()::from);
        List<Optional<Piece>> before = snapshot(board);

        assertEquals(Set.of(at(2, 3)), legalMoves.from(board, at(3, 4)));
        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
        assertEquals(before, snapshot(board));
    }

    @Test
    public void hasAnyFor_onlyPromotionAvailable_leavesBoardUnchanged() {
        Board board = promotionOnlyBoard();
        LegalMoves legalMoves = new SafeMoves(new PieceMoves()::from);
        List<Optional<Piece>> before = snapshot(board);

        assertEquals(Set.of(at(0, 1)), legalMoves.from(board, at(1, 1)));
        assertTrue(legalMoves.hasAnyFor(board, PieceColor.WHITE));
        assertEquals(before, snapshot(board));
    }

    @Test
    public void hasAnyFor_nullArgument_throwsNullPointerException() {
        LegalMoves legalMoves = (board, position) -> Set.of();

        NullPointerException nullBoard = assertThrows(NullPointerException.class,
                () -> legalMoves.hasAnyFor(null, PieceColor.WHITE));
        NullPointerException nullColor = assertThrows(NullPointerException.class,
                () -> legalMoves.hasAnyFor(new Board(), null));

        assertEquals("board must not be null", nullBoard.getMessage());
        assertEquals("color must not be null", nullColor.getMessage());
    }

    private static Board enPassantOnlyBoard() {
        Board board = new Board();
        board.placePiece(at(7, 0), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(5, 2), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(5, 1), piece(PieceType.QUEEN, PieceColor.BLACK));
        board.placePiece(at(3, 4), piece(PieceType.PAWN, PieceColor.WHITE));
        board.placePiece(at(2, 4), piece(PieceType.KNIGHT, PieceColor.BLACK));
        board.placePiece(at(1, 3), piece(PieceType.PAWN, PieceColor.BLACK));
        board.movePiece(at(1, 3), at(3, 3));
        return board;
    }

    private static Board promotionOnlyBoard() {
        Board board = new Board();
        board.placePiece(at(7, 0), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(5, 2), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(5, 1), piece(PieceType.QUEEN, PieceColor.BLACK));
        board.placePiece(at(1, 1), piece(PieceType.PAWN, PieceColor.WHITE));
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

    private static Piece piece(PieceType type, PieceColor color) {
        return new Piece(type, color);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
