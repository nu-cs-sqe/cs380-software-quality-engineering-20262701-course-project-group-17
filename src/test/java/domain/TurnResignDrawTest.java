package domain;

import domain.piece.PieceColor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnResignDrawTest {

    @Test
    public void resign_white_blackWins() {
        Turn turn = newTurn();

        turn.resign();

        GameResult result = turn.getResult().orElseThrow();
        assertEquals(Optional.of(PieceColor.BLACK), result.getWinner());
        assertEquals(EndReason.RESIGNATION, result.getReason());
    }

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

    private Turn newTurn() {
        replay(legalMoves);
        return new Turn(board, selection);
    }
}
