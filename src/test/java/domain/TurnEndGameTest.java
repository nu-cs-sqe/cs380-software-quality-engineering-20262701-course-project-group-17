package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnEndGameTest {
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
    public void click_afterResign_selectsNothing() {
        Turn turn = newTurn();
        turn.resign();

        turn.click(WHITE_PAWN);

        assertNothingSelected();
    }

    @Test
    public void click_afterDraw_selectsNothing() {
        Turn turn = newTurn();
        turn.agreeToDraw();

        turn.click(WHITE_PAWN);

        assertNothingSelected();
    }

    @Test
    public void resign_withSelectedPiece_clearsSelection() {
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.resign();

        assertNothingSelected();
    }

    @Test
    public void agreeToDraw_withSelectedPiece_clearsSelection() {
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.agreeToDraw();

        assertNothingSelected();
    }

    @Test
    public void click_highlightedSquareAfterDraw_movesNothing() {
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);
        turn.agreeToDraw();

        turn.click(WHITE_PAWN_TARGET);

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(WHITE_PAWN));
        assertTrue(board.isEmpty(WHITE_PAWN_TARGET));
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    private void assertNothingSelected() {
        assertEquals(Optional.empty(), selection.getSelected());
        assertEquals(Set.of(), selection.getHighlights());
    }

    private Turn newTurn() {
        expect(legalMoves.from(board, WHITE_PAWN)).andStubReturn(Set.of(WHITE_PAWN_TARGET));
        replay(legalMoves);
        return new Turn(board, selection);
    }
}
