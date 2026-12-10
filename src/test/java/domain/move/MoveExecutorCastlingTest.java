package domain.move;

import domain.*;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class MoveExecutorCastlingTest {
    @Test
    public void execute_whiteKingside_movesKingAndRook() {
        assertCastle(WHITE, 7, 7);
    }

    @Test
    public void execute_blockedCastle_leavesBoardUnchanged() {
        Board board = castleBoard(WHITE, 7, 7);
        Piece blocker = new Piece(KNIGHT, WHITE);
        board.placePiece(at(7, 5), blocker);
        board.placePiece(at(6, 0), new Piece(PAWN, WHITE));
        board.movePiece(at(6, 0), at(5, 0));
        Move before = board.getLastMove().orElseThrow();

        assertThrows(IllegalArgumentException.class, () -> MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6))));

        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 4)));
        assertEquals(Optional.of(new Piece(ROOK, WHITE)), board.getPiece(at(7, 7)));
        assertEquals(Optional.of(blocker), board.getPiece(at(7, 5)));
        assertTrue(board.isEmpty(at(7, 6)));
        assertSame(before, board.getLastMove().orElseThrow());
        assertTrue(board.hasCastlingRight(WHITE, CastlingSide.KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, CastlingSide.QUEEN_SIDE));
    }

    @Test
    public void execute_whiteQueenside_movesKingAndRook() {
        assertCastle(WHITE, 7, 0);
    }

    @Test
    public void execute_blackKingside_movesKingAndRook() {
        assertCastle(BLACK, 0, 7);
    }

    @Test
    public void execute_blackQueenside_movesKingAndRook() {
        assertCastle(BLACK, 0, 0);
    }

    @Test
    public void execute_castle_recordsKingMoveLast() {
        Board board = castleBoard(WHITE, 7, 7);
        board.placePiece(at(6, 0), new Piece(PAWN, WHITE));
        board.movePiece(at(6, 0), at(5, 0));

        MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6)));

        Move lastMove = board.getLastMove().orElseThrow();
        assertEquals(at(7, 4), lastMove.getFrom());
        assertEquals(at(7, 6), lastMove.getTo());
    }

    @Test
    public void execute_castle_returnsNoCapture() {
        Board board = castleBoard(WHITE, 7, 7);

        assertTrue(MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6))).isEmpty());
    }

    @Test
    public void execute_ordinaryKingMove_leavesRooksInPlace() {
        Board board = castleBoard(WHITE, 7, 7);
        Piece rook = new Piece(ROOK, WHITE);
        board.placePiece(at(7, 0), rook);

        MoveExecutor.execute(board, new Move(at(7, 4), at(7, 5)));

        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 5)));
        assertEquals(Optional.of(rook), board.getPiece(at(7, 0)));
        assertEquals(Optional.of(rook), board.getPiece(at(7, 7)));
    }

    @Test
    public void execute_offHomeCastleAttempt_rejectsMove() {
        Board board = new Board();
        Piece king = new Piece(KING, WHITE);
        board.placePiece(at(6, 4), king);

        assertThrows(IllegalArgumentException.class, () -> MoveExecutor.execute(board, new Move(at(6, 4), at(6, 6))));
        assertEquals(Optional.of(king), board.getPiece(at(6, 4)));
    }

    @Test
    public void execute_castle_revokesBothRights() {
        Board board = castleBoard(WHITE, 7, 7);
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        assertTrue(board.hasCastlingRight(WHITE, CastlingSide.KING_SIDE));
        assertTrue(board.hasCastlingRight(WHITE, CastlingSide.QUEEN_SIDE));

        MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6)));

        assertFalse(board.hasCastlingRight(WHITE, CastlingSide.KING_SIDE));
        assertFalse(board.hasCastlingRight(WHITE, CastlingSide.QUEEN_SIDE));
    }

    @Test
    public void execute_rookMovesTwoFiles_keepsOrdinaryMove() {
        Board board = new Board();
        Piece rook = new Piece(ROOK, WHITE);
        board.placePiece(at(7, 4), rook);
        board.placePiece(at(7, 7), rook);

        MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6)));

        assertEquals(Optional.of(rook), board.getPiece(at(7, 6)));
        assertEquals(Optional.of(rook), board.getPiece(at(7, 7)));
        assertTrue(board.isEmpty(at(7, 5)));
    }

    @Test
    public void execute_bothSidesReady_usesRequestedDestination() {
        Board board = castleBoard(WHITE, 7, 7);
        Piece rook = new Piece(ROOK, WHITE);
        board.placePiece(at(7, 0), rook);

        MoveExecutor.execute(board, new Move(at(7, 4), at(7, 2)));

        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 2)));
        assertEquals(Optional.of(rook), board.getPiece(at(7, 3)));
        assertEquals(Optional.of(rook), board.getPiece(at(7, 7)));
        assertTrue(board.isEmpty(at(7, 6)));
    }

    @Test
    public void execute_rightRevoked_rejectsClearCastle() {
        Board board = castleBoard(WHITE, 7, 7);
        board.movePiece(at(7, 4), at(6, 4));
        board.movePiece(at(6, 4), at(7, 4));
        Move before = board.getLastMove().orElseThrow();

        assertThrows(IllegalArgumentException.class, () -> MoveExecutor.execute(board, new Move(at(7, 4), at(7, 6))));

        assertTrue(board.isEmpty(at(7, 5)));
        assertTrue(board.isEmpty(at(7, 6)));
        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 4)));
        assertEquals(Optional.of(new Piece(ROOK, WHITE)), board.getPiece(at(7, 7)));
        assertSame(before, board.getLastMove().orElseThrow());
    }

    private static void assertCastle(PieceColor color, int row, int rookColumn) {
        Board board = castleBoard(color, row, rookColumn);
        int direction = Integer.signum(rookColumn - 4);
        Position kingFrom = at(row, 4);
        Position kingTo = at(row, 4 + 2 * direction);
        Position rookTo = at(row, 4 + direction);

        MoveExecutor.execute(board, new Move(kingFrom, kingTo));

        assertEquals(Optional.of(new Piece(KING, color)), board.getPiece(kingTo));
        assertEquals(Optional.of(new Piece(ROOK, color)), board.getPiece(rookTo));
        assertTrue(board.isEmpty(kingFrom));
        assertTrue(board.isEmpty(at(row, rookColumn)));
    }

    private static Board castleBoard(PieceColor color, int row, int rookColumn) {
        Board board = new Board();
        board.placePiece(at(row, 4), new Piece(KING, color));
        board.placePiece(at(row, rookColumn), new Piece(ROOK, color));
        return board;
    }

    private static Position at(int row, int column) {
        return new Position(row, column);
    }
}
