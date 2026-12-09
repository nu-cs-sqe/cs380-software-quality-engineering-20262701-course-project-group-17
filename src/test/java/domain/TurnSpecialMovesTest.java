package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class TurnSpecialMovesTest {
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, PieceColor.WHITE);
    private static final Piece BLACK_PAWN = new Piece(PieceType.PAWN, PieceColor.BLACK);

    @Test
    public void click_enPassant_capturesPawnBeside() {
        Board board = Board.createStandard();
        Turn turn = new Turn(board, realSelection(board));

        play(turn, at(6, 4), at(4, 4));
        play(turn, at(1, 0), at(2, 0));
        play(turn, at(4, 4), at(3, 4));
        play(turn, at(1, 3), at(3, 3));
        play(turn, at(3, 4), at(2, 3));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(2, 3)));
        assertTrue(board.isEmpty(at(3, 3)));
        assertEquals(List.of(BLACK_PAWN), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    private static PieceSelection realSelection(Board board) {
        return new PieceSelection(board, new SafeMoves(new PieceMoves()::from));
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
