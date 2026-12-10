package domain;

import domain.piece.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.easymock.EasyMock.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnTest {
    private static final Position WHITE_PAWN = new Position(6, 4);
    private static final Position WHITE_PAWN_TARGET = new Position(4, 4);
    private static final Set<Position> WHITE_PAWN_MOVES = Set.of(new Position(5, 4), WHITE_PAWN_TARGET);
    private static final Position BLACK_PAWN = new Position(1, 4);
    private static final Position BLACK_PAWN_TARGET = new Position(3, 4);
    private static final Position BLACK_D_PAWN = new Position(1, 3);
    private static final Position CAPTURE_SQUARE = new Position(3, 3);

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
    public void constructor_newTurn_whiteMovesFirst() {
        Turn turn = newTurn();

        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void constructor_nullBoard_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new Turn(null, selection));

        assertEquals("board must not be null", exception.getMessage());
    }

    @Test
    public void constructor_nullSelection_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new Turn(board, null));

        assertEquals("selection must not be null", exception.getMessage());
    }

    @Test
    public void click_ownPiece_selectsWithoutSwitchingTurn() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();

        turn.click(WHITE_PAWN);

        assertEquals(Optional.of(WHITE_PAWN), selection.getSelected());
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void click_highlightedSquare_movesPiece() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.click(WHITE_PAWN_TARGET);

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(WHITE_PAWN_TARGET));
        assertTrue(board.isEmpty(WHITE_PAWN));
    }

    @Test
    public void click_highlightedSquare_clearsSelection() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.click(WHITE_PAWN_TARGET);

        assertEquals(Optional.empty(), selection.getSelected());
        assertTrue(selection.getHighlights().isEmpty());
    }

    @Test
    public void click_highlightedSquare_switchesTurnToBlack() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.click(WHITE_PAWN_TARGET);

        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_blackMoves_switchesTurnBackToWhite() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        expectMoves(BLACK_PAWN, Set.of(BLACK_PAWN_TARGET));
        Turn turn = newTurn();
        playWhitePawnMove(turn);
        turn.click(BLACK_PAWN);

        turn.click(BLACK_PAWN_TARGET);

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), board.getPiece(BLACK_PAWN_TARGET));
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void click_squareNotHighlighted_doesNotMove() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.click(new Position(3, 3));

        assertBoardIsStandard();
        assertEquals(Optional.of(WHITE_PAWN), selection.getSelected());
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void click_blackPieceOnFirstTurn_doesNothing() {
        Turn turn = newTurn();

        turn.click(BLACK_PAWN);

        assertEquals(Optional.empty(), selection.getSelected());
        assertBoardIsStandard();
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
        verify(legalMoves);
    }

    @Test
    public void click_opponentPieceAfterMove_doesNothing() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        playWhitePawnMove(turn);

        turn.click(WHITE_PAWN_TARGET);

        assertEquals(Optional.empty(), selection.getSelected());
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_squarePieceLeft_doesNothing() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        playWhitePawnMove(turn);

        turn.click(WHITE_PAWN);

        assertEquals(Optional.empty(), selection.getSelected());
        assertTrue(board.isEmpty(WHITE_PAWN));
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_separateEqualPosition_movesPiece() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        turn.click(new Position(4, 4));

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(WHITE_PAWN_TARGET));
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_nullPosition_throwsNullPointerException() {
        Turn turn = newTurn();

        NullPointerException exception = assertThrows(NullPointerException.class, () -> turn.click(null));

        assertEquals("position must not be null", exception.getMessage());
    }

    @Test
    public void getCapturedBy_newTurn_isEmpty() {
        Turn turn = newTurn();

        assertEquals(List.of(), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(List.of(), turn.getCapturedBy(PieceColor.BLACK));
    }

    @Test
    public void click_highlightedOpponentPiece_capturesIt() {
        expectCaptureMoves();
        Turn turn = newTurn();

        playWhitePawnCapture(turn);

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(CAPTURE_SQUARE));
        assertTrue(board.isEmpty(WHITE_PAWN_TARGET));
    }

    @Test
    public void click_capture_recordsCapturedPiece() {
        expectCaptureMoves();
        Turn turn = newTurn();

        playWhitePawnCapture(turn);

        assertEquals(List.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(List.of(), turn.getCapturedBy(PieceColor.BLACK));
    }

    @Test
    public void click_capture_leavesOneFewerPiece() {
        expectCaptureMoves();
        Turn turn = newTurn();

        playWhitePawnCapture(turn);

        assertEquals(31, countPieces());
    }

    @Test
    public void click_capture_switchesTurn() {
        expectCaptureMoves();
        Turn turn = newTurn();

        playWhitePawnCapture(turn);

        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_blackRecaptures_recordsWhitePiece() {
        expectCaptureMoves();
        Position blackQueen = new Position(0, 3);
        expectMoves(blackQueen, Set.of(new Position(1, 3), new Position(2, 3), CAPTURE_SQUARE));
        Turn turn = newTurn();
        playWhitePawnCapture(turn);
        turn.click(blackQueen);

        turn.click(CAPTURE_SQUARE);

        assertEquals(Optional.of(new Piece(PieceType.QUEEN, PieceColor.BLACK)), board.getPiece(CAPTURE_SQUARE));
        assertEquals(List.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), turn.getCapturedBy(PieceColor.BLACK));
        assertEquals(List.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void click_moveToEmptySquare_capturesNothing() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        Turn turn = newTurn();

        playWhitePawnMove(turn);

        assertEquals(List.of(), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(List.of(), turn.getCapturedBy(PieceColor.BLACK));
    }

    @Test
    public void click_highlightedOwnPiece_throwsAndKeepsTurn() {
        Position ownPawn = new Position(6, 3);
        expectMoves(WHITE_PAWN, Set.of(ownPawn));
        Turn turn = newTurn();
        turn.click(WHITE_PAWN);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> turn.click(ownPawn));

        assertEquals("to must not hold a piece of the same color", exception.getMessage());
        assertBoardIsStandard();
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void getCapturedBy_nullCapturer_throwsNullPointerException() {
        Turn turn = newTurn();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> turn.getCapturedBy(null));

        assertEquals("capturer must not be null", exception.getMessage());
    }

    private void expectMoves(Position position, Set<Position> moves) {
        expect(legalMoves.from(board, position)).andStubReturn(moves);
    }

    private void expectCaptureMoves() {
        expectMoves(WHITE_PAWN, WHITE_PAWN_MOVES);
        expectMoves(BLACK_D_PAWN, Set.of(new Position(2, 3), CAPTURE_SQUARE));
        expectMoves(WHITE_PAWN_TARGET, Set.of(new Position(3, 4), CAPTURE_SQUARE));
    }

    private void playWhitePawnCapture(Turn turn) {
        playWhitePawnMove(turn);
        turn.click(BLACK_D_PAWN);
        turn.click(CAPTURE_SQUARE);
        turn.click(WHITE_PAWN_TARGET);
        turn.click(CAPTURE_SQUARE);
    }

    private void playWhitePawnMove(Turn turn) {
        turn.click(WHITE_PAWN);
        turn.click(WHITE_PAWN_TARGET);
    }

    private int countPieces() {
        int count = 0;
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                if (!board.isEmpty(new Position(row, col))) {
                    count++;
                }
            }
        }
        return count;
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
        expect(legalMoves.hasAnyFor(board, PieceColor.WHITE)).andStubReturn(true);
        expect(legalMoves.hasAnyFor(board, PieceColor.BLACK)).andStubReturn(true);
        replay(legalMoves);
        return new Turn(board, selection);
    }
}
