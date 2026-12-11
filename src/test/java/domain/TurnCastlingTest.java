package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnCastlingTest {
    @Test
    public void click_standardOpening_castlesWithDefaultRules() {
        Board board = Board.createStandard();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);
        play(turn, at(7, 6), at(5, 5));
        play(turn, at(0, 6), at(2, 5));
        play(turn, at(6, 6), at(5, 6));
        play(turn, at(1, 6), at(2, 6));
        play(turn, at(7, 5), at(6, 6));
        play(turn, at(0, 5), at(1, 6));

        castle(turn, selection, new Move(at(7, 4), at(7, 6)));
        castle(turn, selection, new Move(at(0, 4), at(0, 6)));

        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 6)));
        assertEquals(Optional.of(new Piece(ROOK, WHITE)), board.getPiece(at(7, 5)));
        assertEquals(Optional.of(new Piece(KING, BLACK)), board.getPiece(at(0, 6)));
        assertEquals(Optional.of(new Piece(ROOK, BLACK)), board.getPiece(at(0, 5)));
    }

    @Test
    public void click_clearQueenside_castlesForEitherColor() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        board.placePiece(at(0, 0), new Piece(ROOK, BLACK));
        board.placePiece(at(4, 3), new Piece(PAWN, WHITE));
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        castle(turn, selection, new Move(at(7, 4), at(7, 2)));
        castle(turn, selection, new Move(at(0, 4), at(0, 2)));

        assertEquals(Optional.of(new Piece(KING, WHITE)), board.getPiece(at(7, 2)));
        assertEquals(Optional.of(new Piece(ROOK, WHITE)), board.getPiece(at(7, 3)));
        assertEquals(Optional.of(new Piece(KING, BLACK)), board.getPiece(at(0, 2)));
        assertEquals(Optional.of(new Piece(ROOK, BLACK)), board.getPiece(at(0, 3)));
    }

    @Test
    public void click_castle_passesTurnOnce() {
        Board board = whiteKingsideBoard();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        castle(turn, selection, new Move(at(7, 4), at(7, 6)));

        assertEquals(BLACK, turn.getCurrentColor());
    }

    private static Board whiteKingsideBoard() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 4), new Piece(KING, BLACK));
        return board;
    }

    @Test
    public void click_afterCastleAndReturn_cannotCastleAgain() {
        Board board = whiteKingsideBoard();
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);
        castle(turn, selection, new Move(at(7, 4), at(7, 6)));

        returnWhitePiecesHome(turn);
        turn.click(at(7, 4));

        assertTrue(selection.getHighlights().contains(at(7, 5)));
        assertFalse(selection.getHighlights().contains(at(7, 6)));
        assertFalse(selection.getHighlights().contains(at(7, 2)));
    }

    private static void returnWhitePiecesHome(Turn turn) {
        play(turn, at(0, 4), at(1, 4));
        play(turn, at(7, 5), at(6, 5));
        play(turn, at(1, 4), at(0, 4));
        play(turn, at(7, 6), at(7, 5));
        play(turn, at(0, 4), at(1, 4));
        play(turn, at(7, 5), at(7, 4));
        play(turn, at(1, 4), at(0, 4));
        play(turn, at(6, 5), at(6, 7));
        play(turn, at(0, 4), at(1, 4));
        play(turn, at(6, 7), at(7, 7));
        play(turn, at(1, 4), at(0, 4));
    }

    @Test
    public void click_castle_clearsSelectionAndHighlights() {
        Board board = whiteKingsideBoard();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        castle(turn, selection, new Move(at(7, 4), at(7, 6)));

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_castle_preservesCaptureLists() {
        Board board = whiteKingsideBoard();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        castle(turn, selection, new Move(at(7, 4), at(7, 6)));

        assertTrue(turn.getCapturedBy(WHITE).isEmpty());
        assertTrue(turn.getCapturedBy(BLACK).isEmpty());
    }

    private static void castle(Turn turn, PieceSelection selection, Move move) {
        turn.click(move.getFrom());
        assertTrue(selection.getHighlights().contains(move.getTo()));
        turn.click(move.getTo());
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int column) {
        return new Position(row, column);
    }
}
