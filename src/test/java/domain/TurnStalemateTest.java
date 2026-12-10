package domain;

import domain.move.PieceMoves;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TurnStalemateTest {
    private final LegalMoves rules = new SafeMoves(new PieceMoves()::from);

    @Test
    public void click_blackStalemated_endsInDraw() {
        Board board = blackStalemateBoard();
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(3, 2), at(2, 1));

        assertFalse(rules.hasAnyFor(board, PieceColor.BLACK));
        assertFalse(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        GameResult result = turn.getResult().orElseThrow();
        assertTrue(result.getWinner().isEmpty());
        assertEquals(EndReason.STALEMATE, result.getReason());
    }

    @Test
    public void click_oneLegalMoveRemains_doesNotEndGame() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(2, 2), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(2, 3), piece(PieceType.QUEEN, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(2, 3), at(1, 3));

        assertEquals(Set.of(at(0, 1)), rules.from(board, at(0, 0)));
        assertFalse(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertTrue(turn.getResult().isEmpty());
    }

    @Test
    public void click_noLegalMoveWhileChecked_remainsCheckmate() {
        Board board = Board.createStandard();
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        playFoolsMate(turn);

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(PieceColor.BLACK, result.getWinner().orElseThrow());
        assertEquals(EndReason.CHECKMATE, result.getReason());
    }

    @Test
    public void click_checkWithOneEscape_doesNotEndGame() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(2, 2), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(1, 2), piece(PieceType.QUEEN, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(1, 2), at(0, 2));

        assertTrue(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertEquals(Set.of(at(1, 0)), rules.from(board, at(0, 0)));
        assertTrue(turn.getResult().isEmpty());
    }

    @Test
    public void click_whiteStalemated_endsInDraw() {
        Board board = new Board();
        board.placePiece(at(7, 7), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(6, 6), piece(PieceType.PAWN, PieceColor.WHITE));
        board.placePiece(at(5, 5), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(4, 5), piece(PieceType.QUEEN, PieceColor.BLACK));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(6, 6), at(5, 6));
        play(turn, at(4, 5), at(5, 6));

        assertEquals(piece(PieceType.QUEEN, PieceColor.BLACK),
                board.getPiece(at(5, 6)).orElseThrow());
        assertFalse(rules.hasAnyFor(board, PieceColor.WHITE));
        assertFalse(new CheckDetector().isInCheck(board, PieceColor.WHITE));
        GameResult result = turn.getResult().orElseThrow();
        assertTrue(result.getWinner().isEmpty());
        assertEquals(EndReason.STALEMATE, result.getReason());
    }

    @Test
    public void click_stalemate_clearsSelectionAndHighlights() {
        Board board = blackStalemateBoard();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);

        play(turn, at(3, 2), at(2, 1));

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_pieceAfterStalemate_selectsNothing() {
        Board board = blackStalemateBoard();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);
        play(turn, at(3, 2), at(2, 1));

        turn.click(at(0, 0));

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_stalemate_keepsFinalBoard() {
        Board board = blackStalemateBoard();
        Turn turn = new Turn(board, new PieceSelection(board, rules));
        Board expected = new Board();
        expected.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        expected.placePiece(at(2, 2), piece(PieceType.KING, PieceColor.WHITE));
        expected.placePiece(at(2, 1), piece(PieceType.QUEEN, PieceColor.WHITE));

        play(turn, at(3, 2), at(2, 1));

        assertSamePosition(expected, board);
    }

    private static void playFoolsMate(Turn turn) {
        play(turn, at(6, 5), at(5, 5));
        play(turn, at(1, 4), at(3, 4));
        play(turn, at(6, 6), at(4, 6));
        play(turn, at(0, 3), at(4, 7));
    }

    private static Board blackStalemateBoard() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(2, 2), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(3, 2), piece(PieceType.QUEEN, PieceColor.WHITE));
        return board;
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static void assertSamePosition(Board expected, Board actual) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = at(row, col);
                assertEquals(expected.getPiece(position), actual.getPiece(position));
            }
        }
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    private static Piece piece(PieceType type, PieceColor color) {
        return new Piece(type, color);
    }
}
