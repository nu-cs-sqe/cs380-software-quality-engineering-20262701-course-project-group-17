package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
