package domain;

import domain.piece.Piece;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KNIGHT;
import static domain.piece.PieceType.PAWN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class EndOfGameIntegrationTest {
    private Board board;
    private PieceSelection selection;
    private Turn turn;

    @BeforeEach
    public void setUp() {
        board = Board.createStandard();
        selection = new PieceSelection(board);
        turn = new Turn(board, selection);
    }

    @Test
    public void foolsMate_blackWinsByCheckmate() {
        playFoolsMate();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(EndReason.CHECKMATE, result.getReason());
        assertEquals(BLACK, result.getWinner().orElseThrow());
    }

    @Test
    public void loydStalemate_endsInDrawWithNoWinner() {
        playLoydStalemate();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(EndReason.STALEMATE, result.getReason());
        assertTrue(result.getWinner().isEmpty());
    }

    @Test
    public void resignMidGame_opponentWins() {
        playOpening();
        turn.resign();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(EndReason.RESIGNATION, result.getReason());
        assertEquals(BLACK, result.getWinner().orElseThrow());
    }

    @Test
    public void resignMidGame_noFurtherMoveAccepted() {
        playOpening();
        turn.resign();
        GameResult result = turn.getResult().orElseThrow();

        play("g1", "f3");

        assertEquals(new Piece(KNIGHT, WHITE), board.getPiece(square("g1")).orElseThrow());
        assertTrue(board.isEmpty(square("f3")));
        assertSame(result, turn.getResult().orElseThrow());
    }

    @Test
    public void agreeToDrawMidGame_endsInDraw() {
        playOpening();
        turn.agreeToDraw();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(EndReason.AGREEMENT, result.getReason());
        assertTrue(result.getWinner().isEmpty());
    }

    @Test
    public void foolsMate_clickPieceAfterwards_selectsNothing() {
        playFoolsMate();

        assertClickSelectsNothing("a2");
    }

    @Test
    public void loydStalemate_clickPieceAfterwards_selectsNothing() {
        playLoydStalemate();

        assertClickSelectsNothing("g6");
    }

    @Test
    public void resignMidGame_clickPieceAfterwards_selectsNothing() {
        playOpening();
        turn.resign();

        assertClickSelectsNothing("g1");
    }

    @Test
    public void agreeToDrawMidGame_clickPieceAfterwards_selectsNothing() {
        playOpening();
        turn.agreeToDraw();

        assertClickSelectsNothing("g1");
    }

    private void assertClickSelectsNothing(String name) {
        turn.click(square(name));

        assertTrue(selection.getSelected().isEmpty());
        assertTrue(selection.getHighlights().isEmpty());
    }

    private void playOpening() {
        play("e2", "e4", "e7", "e5");

        assertEquals(Optional.of(new Piece(PAWN, WHITE)), board.getPiece(square("e4")));
        assertEquals(Optional.of(new Piece(PAWN, BLACK)), board.getPiece(square("e5")));
    }

    private void playFoolsMate() {
        play("f2", "f3", "e7", "e5");
        play("g2", "g4", "d8", "h4");
    }

    private void playLoydStalemate() {
        play("e2", "e3", "a7", "a5");
        play("d1", "h5", "a8", "a6");
        play("h5", "a5", "h7", "h5");
        play("h2", "h4", "a6", "h6");
        play("a5", "c7", "f7", "f6");
        play("c7", "d7", "e8", "f7");
        play("d7", "b7", "d8", "d3");
        play("b7", "b8", "d3", "h7");
        play("b8", "c8", "f7", "g6");
        play("c8", "e6");
    }

    private void play(String... squares) {
        for (String name : squares) {
            turn.click(square(name));
        }
    }

    private static Position square(String name) {
        int column = name.charAt(0) - 'a';
        int row = '8' - name.charAt(1);
        return new Position(row, column);
    }
}
