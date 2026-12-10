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

public class TurnCheckmateTest {
    private final LegalMoves rules = new SafeMoves(new PieceMoves()::from);

    @Test
    public void click_noLegalMoveWithoutCheck_doesNotEndWithCheckmate() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(2, 2), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(3, 2), piece(PieceType.QUEEN, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(3, 2), at(2, 1));

        assertFalse(rules.hasAnyFor(board, PieceColor.BLACK));
        assertFalse(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertTrue(turn.getResult()
                .filter(gameResult -> gameResult.getReason() == EndReason.CHECKMATE)
                .isEmpty());
    }

    @Test
    public void click_foolsMate_endsWithBlackWinner() {
        Board board = Board.createStandard();
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(6, 5), at(5, 5));
        play(turn, at(1, 4), at(3, 4));
        play(turn, at(6, 6), at(4, 6));
        play(turn, at(0, 3), at(4, 7));

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(PieceColor.BLACK, result.getWinner().orElseThrow());
        assertEquals(EndReason.CHECKMATE, result.getReason());
    }

    @Test
    public void click_checkWithKingEscape_doesNotEndGame() {
        Board board = new Board();
        board.placePiece(at(0, 6), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(7, 7), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(7, 0), piece(PieceType.ROOK, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(7, 0), at(0, 0));

        assertTrue(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertFalse(rules.from(board, at(0, 6)).isEmpty());
        assertTrue(turn.getResult().isEmpty());
    }

    @Test
    public void click_checkWithAttackerCapture_doesNotEndGame() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(7, 7), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(2, 0), piece(PieceType.ROOK, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(2, 0), at(1, 0));

        assertTrue(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertTrue(rules.from(board, at(0, 0)).contains(at(1, 0)));
        assertTrue(turn.getResult().isEmpty());
    }

    @Test
    public void click_checkWithBlockingMove_doesNotEndGame() {
        Board board = new Board();
        board.placePiece(at(0, 6), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(2, 2), piece(PieceType.KNIGHT, PieceColor.BLACK));
        board.placePiece(at(1, 5), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(1, 6), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(1, 7), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(7, 7), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(7, 0), piece(PieceType.ROOK, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(7, 0), at(0, 0));

        assertTrue(new CheckDetector().isInCheck(board, PieceColor.BLACK));
        assertEquals(Set.of(at(0, 1), at(0, 3)), rules.from(board, at(2, 2)));
        assertTrue(turn.getResult().isEmpty());
    }

    @Test
    public void click_backRankMate_endsWithWhiteWinner() {
        Board board = new Board();
        board.placePiece(at(0, 6), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(1, 5), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(1, 6), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(1, 7), piece(PieceType.PAWN, PieceColor.BLACK));
        board.placePiece(at(7, 7), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(7, 0), piece(PieceType.ROOK, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(7, 0), at(0, 0));

        assertFalse(rules.hasAnyFor(board, PieceColor.BLACK));
        GameResult result = turn.getResult().orElseThrow();
        assertEquals(PieceColor.WHITE, result.getWinner().orElseThrow());
        assertEquals(EndReason.CHECKMATE, result.getReason());
    }

    @Test
    public void click_promotionDeliversMate_promotesBeforeEnding() {
        Board board = new Board();
        board.placePiece(at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(at(1, 2), piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(1, 1), piece(PieceType.PAWN, PieceColor.WHITE));
        Turn turn = new Turn(board, new PieceSelection(board, rules));

        play(turn, at(1, 1), at(0, 1));

        assertEquals(piece(PieceType.QUEEN, PieceColor.WHITE),
                board.getPiece(at(0, 1)).orElseThrow());
        GameResult result = turn.getResult().orElseThrow();
        assertEquals(PieceColor.WHITE, result.getWinner().orElseThrow());
        assertEquals(EndReason.CHECKMATE, result.getReason());
    }

    @Test
    public void click_checkmate_clearsSelectionAndHighlights() {
        Board board = Board.createStandard();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);

        playFoolsMate(turn);

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_pieceAfterCheckmate_selectsNothing() {
        Board board = Board.createStandard();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);
        playFoolsMate(turn);

        turn.click(at(6, 0));

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_moveAfterCheckmate_keepsFinalBoard() {
        Board board = Board.createStandard();
        Turn turn = new Turn(board, new PieceSelection(board, rules));
        playFoolsMate(turn);
        Board finalPosition = board.copy();

        play(turn, at(6, 0), at(5, 0));

        assertSamePosition(finalPosition, board);
    }

    private static void playFoolsMate(Turn turn) {
        play(turn, at(6, 5), at(5, 5));
        play(turn, at(1, 4), at(3, 4));
        play(turn, at(6, 6), at(4, 6));
        play(turn, at(0, 3), at(4, 7));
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
