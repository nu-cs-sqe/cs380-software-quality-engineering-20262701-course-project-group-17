package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class BoardLastMoveTest {
    @Test
    public void getLastMove_noMoves_isEmpty() {
        assertTrue(Board.createStandard().getLastMove().isEmpty());
    }

    @Test
    public void getLastMove_afterOneMove_returnsIt() {
        Board board = Board.createStandard();

        board.movePiece(at(6, 4), at(4, 4));

        assertLastMove(board, at(6, 4), at(4, 4));
    }

    @Test
    public void getLastMove_afterTwoMoves_returnsTheSecond() {
        Board board = Board.createStandard();

        board.movePiece(at(6, 4), at(4, 4));
        board.movePiece(at(1, 3), at(3, 3));

        assertLastMove(board, at(1, 3), at(3, 3));
    }

    @Test
    public void getLastMove_rejectedMove_keepsPreviousMove() {
        Board board = Board.createStandard();
        board.movePiece(at(6, 4), at(4, 4));

        assertThrows(IllegalArgumentException.class, () -> board.movePiece(at(7, 0), at(6, 0)));

        assertLastMove(board, at(6, 4), at(4, 4));
    }

    @Test
    public void copy_afterMove_keepsLastMove() {
        Board board = Board.createStandard();
        board.movePiece(at(6, 4), at(4, 4));

        Board copy = board.copy();

        assertLastMove(copy, at(6, 4), at(4, 4));
    }

    @Test
    public void removePiece_occupiedSquare_returnsAndRemovesPiece() {
        Board board = Board.createStandard();

        Optional<Piece> removed = board.removePiece(at(6, 4));

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), removed);
        assertTrue(board.isEmpty(at(6, 4)));
    }

    @Test
    public void removePiece_emptySquare_returnsEmpty() {
        Board board = Board.createStandard();

        Optional<Piece> removed = board.removePiece(at(4, 4));

        assertTrue(removed.isEmpty());
        assertEquals(32, countPieces(board));
    }

    @Test
    public void removePiece_nullPosition_throwsNullPointerException() {
        Board board = Board.createStandard();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> board.removePiece(null));

        assertEquals("position must not be null", exception.getMessage());
    }

    private static int countPieces(Board board) {
        int count = 0;
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                count += board.isEmpty(at(row, col)) ? 0 : 1;
            }
        }
        return count;
    }

    private static void assertLastMove(Board board, Position from, Position to) {
        Move lastMove = board.getLastMove().orElseThrow();
        assertEquals(from, lastMove.getFrom());
        assertEquals(to, lastMove.getTo());
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
