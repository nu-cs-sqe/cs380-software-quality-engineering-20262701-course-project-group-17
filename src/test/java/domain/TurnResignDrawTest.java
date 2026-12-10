package domain;

import domain.piece.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnResignDrawTest {
    private static final Position WHITE_PAWN = new Position(6, 4);
    private static final Position WHITE_PAWN_TARGET = new Position(4, 4);

    private Board board;
    private LegalMoves legalMoves;
    private PieceSelection selection;

    @BeforeEach
    public void setUp() {
        board = Board.createStandard();
        legalMoves = createMock(LegalMoves.class);
        selection = new PieceSelection(board, legalMoves);
    }

    @Test
    public void getResult_newTurn_isEmpty() {
        Turn turn = newTurn();

        assertEquals(Optional.empty(), turn.getResult());
    }

    @Test
    public void resign_white_blackWins() {
        Turn turn = newTurn();

        turn.resign();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(Optional.of(PieceColor.BLACK), result.getWinner());
        assertEquals(EndReason.RESIGNATION, result.getReason());
    }

    @Test
    public void resign_black_whiteWins() {
        Turn turn = newTurn();
        playWhitePawnMove(turn);

        turn.resign();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(Optional.of(PieceColor.WHITE), result.getWinner());
        assertEquals(EndReason.RESIGNATION, result.getReason());
    }

    @Test
    public void agreeToDraw_newTurn_endsInDraw() {
        Turn turn = newTurn();

        turn.agreeToDraw();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(Optional.empty(), result.getWinner());
        assertEquals(EndReason.AGREEMENT, result.getReason());
    }

    @Test
    public void agreeToDraw_blackTurn_endsInDraw() {
        Turn turn = newTurn();
        playWhitePawnMove(turn);

        turn.agreeToDraw();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(Optional.empty(), result.getWinner());
        assertEquals(EndReason.AGREEMENT, result.getReason());
    }

    @Test
    public void resign_gameOver_throwsIllegalStateException() {
        Turn turn = newTurn();
        turn.resign();

        IllegalStateException exception = assertThrows(IllegalStateException.class, turn::resign);

        assertEquals("game is already over", exception.getMessage());
        assertEquals(Optional.of(PieceColor.BLACK), turn.getResult().orElseThrow().getWinner());
    }

    @Test
    public void agreeToDraw_afterResign_throwsIllegalStateException() {
        Turn turn = newTurn();
        turn.resign();

        IllegalStateException exception = assertThrows(IllegalStateException.class, turn::agreeToDraw);

        assertEquals("game is already over", exception.getMessage());
        assertEquals(Optional.of(PieceColor.BLACK), turn.getResult().orElseThrow().getWinner());
    }

    @Test
    public void resign_afterDraw_throwsIllegalStateException() {
        Turn turn = newTurn();
        turn.agreeToDraw();

        IllegalStateException exception = assertThrows(IllegalStateException.class, turn::resign);

        assertEquals("game is already over", exception.getMessage());
        assertEquals(Optional.empty(), turn.getResult().orElseThrow().getWinner());
    }

    @Test
    public void resign_white_keepsBoardAndTurn() {
        Turn turn = newTurn();

        turn.resign();

        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
        assertBoardIsStandard();
    }

    private void playWhitePawnMove(Turn turn) {
        turn.click(WHITE_PAWN);
        turn.click(WHITE_PAWN_TARGET);
    }

    private void assertBoardIsStandard() {
        Board standard = Board.createStandard();
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                assertEquals(standard.getPiece(position), board.getPiece(position));
            }
        }
    }

    private Turn newTurn() {
        expect(legalMoves.from(board, WHITE_PAWN)).andStubReturn(Set.of(WHITE_PAWN_TARGET));
        expect(legalMoves.hasAnyFor(board, PieceColor.WHITE)).andStubReturn(true);
        expect(legalMoves.hasAnyFor(board, PieceColor.BLACK)).andStubReturn(true);
        replay(legalMoves);
        return new Turn(board, selection);
    }
}
