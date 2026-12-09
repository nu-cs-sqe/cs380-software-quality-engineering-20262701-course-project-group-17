package domain.move;

import domain.Board;
import domain.Move;
import domain.Position;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MoveExecutorTest {
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, PieceColor.WHITE);

    @Test
    public void execute_toEmptySquare_movesAndCapturesNothing() {
        Board board = Board.createStandard();

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(6, 4), at(4, 4)));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(4, 4)));
        assertTrue(board.isEmpty(at(6, 4)));
        assertTrue(captured.isEmpty());
    }

    @Test
    public void execute_ontoOpponent_returnsCapturedPiece() {
        Board board = new Board();
        board.placePiece(at(7, 0), new Piece(PieceType.ROOK, PieceColor.WHITE));
        board.placePiece(at(0, 0), new Piece(PieceType.KNIGHT, PieceColor.BLACK));

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(7, 0), at(0, 0)));

        assertEquals(Optional.of(new Piece(PieceType.ROOK, PieceColor.WHITE)), board.getPiece(at(0, 0)));
        assertEquals(Optional.of(new Piece(PieceType.KNIGHT, PieceColor.BLACK)), captured);
    }

    @Test
    public void execute_whiteEnPassant_removesPawnBeside() {
        Board board = blackPawnJustDoubleStepped();

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(3, 4), at(2, 3)));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(2, 3)));
        assertTrue(board.isEmpty(at(3, 3)));
        assertTrue(board.isEmpty(at(3, 4)));
        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), captured);
    }

    @Test
    public void execute_blackEnPassant_removesPawnBeside() {
        Board board = new Board();
        board.placePiece(at(4, 3), new Piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(6, 4), WHITE_PAWN);
        board.movePiece(at(6, 4), at(4, 4));

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(4, 3), at(5, 4)));

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), board.getPiece(at(5, 4)));
        assertTrue(board.isEmpty(at(4, 4)));
        assertEquals(Optional.of(WHITE_PAWN), captured);
    }

    @Test
    public void execute_pawnMovesStraight_leavesPawnBeside() {
        Board board = blackPawnJustDoubleStepped();

        Optional<Piece> captured = MoveExecutor.execute(board, new Move(at(3, 4), at(2, 4)));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(2, 4)));
        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), board.getPiece(at(3, 3)));
        assertTrue(captured.isEmpty());
    }

    @Test
    public void execute_nullArgument_throwsNullPointerException() {
        Board board = Board.createStandard();
        Move move = new Move(at(6, 4), at(4, 4));

        NullPointerException nullBoard = assertThrows(NullPointerException.class,
                () -> MoveExecutor.execute(null, move));
        NullPointerException nullMove = assertThrows(NullPointerException.class,
                () -> MoveExecutor.execute(board, null));

        assertEquals("board must not be null", nullBoard.getMessage());
        assertEquals("move must not be null", nullMove.getMessage());
    }

    private static Board blackPawnJustDoubleStepped() {
        Board board = new Board();
        board.placePiece(at(3, 4), WHITE_PAWN);
        board.placePiece(at(1, 3), new Piece(PieceType.PAWN, PieceColor.BLACK));
        board.movePiece(at(1, 3), at(3, 3));
        return board;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
