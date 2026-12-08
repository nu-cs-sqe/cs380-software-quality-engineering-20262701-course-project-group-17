package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class BoardMovePieceTest {
    @Test
    public void movePiece_toNeighbour_movesPieceAndEmptiesFrom() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());

        board.movePiece(new Position(3, 4), new Position(3, 5));

        assertPiece(PieceType.KING, PieceColor.WHITE, board.getPiece(new Position(3, 5)));
        assertTrue(board.isEmpty(new Position(3, 4)));
    }

    @Test
    public void movePiece_oppositeCorners_doesNotSwapRowAndCol() {
        Board board = new Board();
        board.placePiece(new Position(0, 7), new Piece(PieceType.QUEEN, PieceColor.BLACK));

        board.movePiece(new Position(0, 7), new Position(7, 0));

        assertPiece(PieceType.QUEEN, PieceColor.BLACK, board.getPiece(new Position(7, 0)));
        assertTrue(board.isEmpty(new Position(0, 7)));
    }

    @Test
    public void movePiece_emptyFrom_throwsIllegalArgumentException() {
        Board board = new Board();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> board.movePiece(new Position(3, 4), new Position(3, 5)));

        assertEquals("from must hold a piece", exception.getMessage());
    }

    @Test
    public void movePiece_sameFromAndTo_throwsIllegalArgumentException() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> board.movePiece(new Position(3, 4), new Position(3, 4)));

        assertEquals("from and to must be different", exception.getMessage());
        assertPiece(PieceType.KING, PieceColor.WHITE, board.getPiece(new Position(3, 4)));
    }

    @Test
    public void movePiece_nullFrom_throwsNullPointerException() {
        Board board = new Board();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.movePiece(null, new Position(3, 5)));

        assertEquals("from must not be null", exception.getMessage());
    }

    @Test
    public void movePiece_nullTo_throwsNullPointerException() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.movePiece(new Position(3, 4), null));

        assertEquals("to must not be null", exception.getMessage());
    }

    @Test
    public void movePiece_ontoOpponentPiece_capturesIt() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());
        board.placePiece(new Position(3, 5), new Piece(PieceType.QUEEN, PieceColor.BLACK));

        Optional<Piece> captured = board.movePiece(new Position(3, 4), new Position(3, 5));

        assertEquals(Optional.of(new Piece(PieceType.QUEEN, PieceColor.BLACK)), captured);
        assertPiece(PieceType.KING, PieceColor.WHITE, board.getPiece(new Position(3, 5)));
        assertTrue(board.isEmpty(new Position(3, 4)));
    }

    @Test
    public void movePiece_toEmptySquare_capturesNothing() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());

        Optional<Piece> captured = board.movePiece(new Position(3, 4), new Position(3, 5));

        assertEquals(Optional.empty(), captured);
    }

    @Test
    public void movePiece_ontoWhitePiece_throwsIllegalArgumentException() {
        Board board = new Board();
        board.placePiece(new Position(3, 4), whiteKing());
        board.placePiece(new Position(3, 5), new Piece(PieceType.QUEEN, PieceColor.WHITE));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> board.movePiece(new Position(3, 4), new Position(3, 5)));

        assertEquals("to must not hold a piece of the same color", exception.getMessage());
        assertPiece(PieceType.KING, PieceColor.WHITE, board.getPiece(new Position(3, 4)));
        assertPiece(PieceType.QUEEN, PieceColor.WHITE, board.getPiece(new Position(3, 5)));
    }

    @Test
    public void movePiece_ontoBlackPiece_throwsIllegalArgumentException() {
        Board board = new Board();
        board.placePiece(new Position(0, 0), new Piece(PieceType.ROOK, PieceColor.BLACK));
        board.placePiece(new Position(0, 1), new Piece(PieceType.KNIGHT, PieceColor.BLACK));

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> board.movePiece(new Position(0, 0), new Position(0, 1)));

        assertEquals("to must not hold a piece of the same color", exception.getMessage());
        assertPiece(PieceType.ROOK, PieceColor.BLACK, board.getPiece(new Position(0, 0)));
        assertPiece(PieceType.KNIGHT, PieceColor.BLACK, board.getPiece(new Position(0, 1)));
    }

    @Test
    public void movePiece_blackCapturesInCorner_capturesWhitePiece() {
        Board board = new Board();
        board.placePiece(new Position(0, 0), new Piece(PieceType.ROOK, PieceColor.BLACK));
        board.placePiece(new Position(7, 7), new Piece(PieceType.ROOK, PieceColor.WHITE));

        Optional<Piece> captured = board.movePiece(new Position(0, 0), new Position(7, 7));

        assertEquals(Optional.of(new Piece(PieceType.ROOK, PieceColor.WHITE)), captured);
        assertPiece(PieceType.ROOK, PieceColor.BLACK, board.getPiece(new Position(7, 7)));
        assertTrue(board.isEmpty(new Position(0, 0)));
    }

    private static Piece whiteKing() {
        return new Piece(PieceType.KING, PieceColor.WHITE);
    }

    private static void assertPiece(PieceType type, PieceColor color, Optional<Piece> actual) {
        assertTrue(actual.isPresent(), "expected a " + color + " " + type + " but the square was empty");
        assertEquals(type, actual.get().getType());
        assertEquals(color, actual.get().getColor());
    }
}
