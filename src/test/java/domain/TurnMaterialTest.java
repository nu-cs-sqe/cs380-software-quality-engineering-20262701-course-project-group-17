package domain;

import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.List;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnMaterialTest {
    @Test
    public void getMaterialAdvantage_newGame_isEven() {
        Turn turn = newGame();

        assertEquals(0, turn.getMaterialAdvantage(WHITE));
        assertEquals(0, turn.getMaterialAdvantage(BLACK));
    }

    private static Turn newGame() {
        Board board = Board.createStandard();
        return new Turn(board, new PieceSelection(board));
    }

    @Test
    public void getMaterialAdvantage_afterWhiteCapturesPawn_whiteAheadByOne() {
        Turn turn = newGame();

        play(turn, at(6, 4), at(4, 4));
        play(turn, at(1, 3), at(3, 3));
        play(turn, at(4, 4), at(3, 3));

        assertEquals(1, turn.getMaterialAdvantage(WHITE));
        assertEquals(-1, turn.getMaterialAdvantage(BLACK));
    }

    @Test
    public void getMaterialAdvantage_promotedQueenCaptured_countsAsPawn() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(0, 7), new Piece(KING, BLACK));
        board.placePiece(at(1, 1), new Piece(PAWN, WHITE));
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));
        Turn turn = new Turn(board, new PieceSelection(board));

        play(turn, at(1, 1), at(0, 1));
        play(turn, at(0, 0), at(0, 1));

        assertEquals(List.of(new Piece(QUEEN, WHITE)), turn.getCapturedBy(BLACK));
        assertEquals(-1, turn.getMaterialAdvantage(WHITE));
        assertEquals(1, turn.getMaterialAdvantage(BLACK));
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
