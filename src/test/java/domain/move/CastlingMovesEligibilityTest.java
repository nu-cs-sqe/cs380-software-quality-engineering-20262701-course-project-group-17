package domain.move;

import domain.*;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.*;

public class CastlingMovesEligibilityTest {
    private final CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

    @Test
    public void from_whiteKingSideReady_addsCastleDestination() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_whiteQueenSideReady_addsCastleDestination() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    @Test
    public void from_blackKingSideReady_addsCastleDestination() {
        Board board = new Board();
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));

        assertTrue(moves.from(board, at(0, 4)).contains(at(0, 6)));
    }

    @Test
    public void from_blackQueenSideReady_addsCastleDestination() {
        Board board = new Board();
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));

        assertTrue(moves.from(board, at(0, 4)).contains(at(0, 2)));
    }

    @Test
    public void from_bothSidesReady_addsBothDestinations() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertEquals(Set.of(at(7, 2), at(7, 6)), moves.from(board, at(7, 4)));
    }

    @Test
    public void from_nonKingOnHomeSquare_omitsCastles() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingOffHomeSquare_omitsCastles() {
        Board board = new Board();
        board.placePiece(at(6, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));

        assertFalse(moves.from(board, at(6, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_blackKingOnWhiteHome_omitsCastles() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, BLACK));
        board.placePiece(at(7, 7), new Piece(ROOK, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_missingKingSideRook_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_opponentKingSideRook_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, BLACK));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_wrongPieceOnRookSquare_omitsCastle() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(KNIGHT, WHITE));

        assertFalse(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingMovedAwayAndBack_omitsBothCastles() {
        Board board = new Board();
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));
        board.placePiece(at(0, 7), new Piece(ROOK, BLACK));
        board.movePiece(at(0, 4), at(1, 4));
        board.movePiece(at(1, 4), at(0, 4));

        Set<Position> destinations = moves.from(board, at(0, 4));

        assertFalse(destinations.contains(at(0, 2)));
        assertFalse(destinations.contains(at(0, 6)));
    }

    @Test
    public void from_kingSideRookMovedAwayAndBack_omitsOnlyKingSide() {
        Board board = whiteBothSidesReady();
        board.movePiece(at(7, 7), at(6, 7));
        board.movePiece(at(6, 7), at(7, 7));

        Set<Position> destinations = moves.from(board, at(7, 4));

        assertFalse(destinations.contains(at(7, 6)));
        assertTrue(destinations.contains(at(7, 2)));
    }

    @Test
    public void from_queenSideRookMovedAwayAndBack_omitsOnlyQueenSide() {
        Board board = whiteBothSidesReady();
        board.movePiece(at(7, 0), at(6, 0));
        board.movePiece(at(6, 0), at(7, 0));

        Set<Position> destinations = moves.from(board, at(7, 4));

        assertFalse(destinations.contains(at(7, 2)));
        assertTrue(destinations.contains(at(7, 6)));
    }

    @Test
    public void from_queenSideRookMoved_keepsKingSide() {
        Board board = whiteBothSidesReady();
        board.movePiece(at(7, 0), at(6, 0));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 6)));
    }

    @Test
    public void from_kingSideRookMoved_keepsQueenSide() {
        Board board = whiteBothSidesReady();
        board.movePiece(at(7, 7), at(6, 7));

        assertTrue(moves.from(board, at(7, 4)).contains(at(7, 2)));
    }

    private static Board whiteBothSidesReady() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        return board;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
