package domain.move;

import domain.*;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.*;

public class CastlingMovesTest {
    @Test
    public void from_nonKing_preservesOrdinaryDestinations() {
        Board board = new Board();
        board.placePiece(at(4, 4), new Piece(ROOK, WHITE));
        LegalMoves ordinary = (ignoredBoard, ignoredPosition) -> Set.of(at(4, 5));

        Set<Position> destinations = new CastlingMoves(ordinary).from(board, at(4, 4));

        assertEquals(Set.of(at(4, 5)), destinations);
    }

    @Test
    public void constructor_nullCandidates_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new CastlingMoves(null));

        assertEquals("candidates must not be null", exception.getMessage());
    }

    @Test
    public void from_nullBoard_throwsNullPointerException() {
        CastlingMoves moves = new CastlingMoves(new PieceMoves()::from);

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> moves.from(null, at(4, 4)));

        assertEquals("board must not be null", exception.getMessage());
    }

    @Test
    public void from_nullPosition_throwsNullPointerException() {
        CastlingMoves moves = new CastlingMoves(new PieceMoves()::from);

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> moves.from(new Board(), null));

        assertEquals("position must not be null", exception.getMessage());
    }

    @Test
    public void from_emptySquare_throwsIllegalArgumentException() {
        CastlingMoves moves = new CastlingMoves(new PieceMoves()::from);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> moves.from(new Board(), at(4, 4)));

        assertEquals("position must hold a piece", exception.getMessage());
    }

    @Test
    public void from_nullBoardWithPermissiveCandidates_throwsNullPointerException() {
        CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> moves.from(null, at(7, 4)));

        assertEquals("board must not be null", exception.getMessage());
    }

    @Test
    public void from_nullPositionWithPermissiveCandidates_throwsNullPointerException() {
        CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> moves.from(new Board(), null));

        assertEquals("position must not be null", exception.getMessage());
    }

    @Test
    public void from_emptySourceWithPermissiveCandidates_throwsIllegalArgumentException() {
        CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> moves.from(new Board(), at(7, 4)));

        assertEquals("position must hold a piece", exception.getMessage());
    }

    @Test
    public void from_castlingReady_retainsOrdinaryKingMoves() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        LegalMoves ordinary = (ignoredBoard, ignoredPosition) -> Set.of(at(6, 3), at(6, 4));

        Set<Position> destinations = new CastlingMoves(ordinary).from(board, at(7, 4));

        assertEquals(Set.of(at(6, 3), at(6, 4), at(7, 6)), destinations);
    }

    @Test
    public void from_existingCastleDestination_hasNoDuplicate() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        LegalMoves existing = (ignoredBoard, ignoredPosition) -> Set.of(at(7, 6));

        Set<Position> destinations = new CastlingMoves(existing).from(board, at(7, 4));

        assertEquals(Set.of(at(7, 6)), destinations);
    }

    @Test
    public void from_result_cannotBeChanged() {
        Board board = new Board();
        board.placePiece(at(4, 4), new Piece(ROOK, WHITE));
        LegalMoves ordinary = (ignoredBoard, ignoredPosition) -> Set.of(at(4, 5));
        Set<Position> destinations = new CastlingMoves(ordinary).from(board, at(4, 4));

        assertThrows(UnsupportedOperationException.class,
                () -> destinations.add(at(4, 6)));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
