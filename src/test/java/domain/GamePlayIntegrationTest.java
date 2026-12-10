package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GamePlayIntegrationTest {
    private final LegalMoves rules = new SafeMoves(new PieceMoves()::from);
    private Board board;
    private PieceSelection selection;
    private Turn turn;

    @BeforeEach
    public void setUp() {
        board = Board.createStandard();
        selection = new PieceSelection(board, rules);
        turn = new Turn(board, selection);
    }

    @Test
    public void openingMoves_e4e5Nf3_piecesLandAndTurnAlternates() {
        play(at(6, 4), at(4, 4));
        play(at(1, 4), at(3, 4));
        play(at(7, 6), at(5, 5));

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(at(4, 4)));
        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.BLACK)), board.getPiece(at(3, 4)));
        assertEquals(Optional.of(new Piece(PieceType.KNIGHT, PieceColor.WHITE)), board.getPiece(at(5, 5)));
        assertTrue(board.isEmpty(at(7, 6)));
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void selectKnight_afterE4E5_highlightsRealKnightMoves() {
        play(at(6, 4), at(4, 4));
        play(at(1, 4), at(3, 4));

        turn.click(at(7, 6));

        assertEquals(Set.of(at(5, 5), at(5, 7), at(6, 4)), selection.getHighlights());
    }

    @Test
    public void inCheck_onlyBlockingMovesAreHighlighted() {
        play(at(6, 3), at(4, 3));
        play(at(1, 4), at(3, 4));
        play(at(7, 6), at(5, 5));
        play(at(0, 5), at(4, 1));

        turn.click(at(6, 2));
        Set<Position> pawnMoves = selection.getHighlights();
        turn.click(at(7, 1));
        Set<Position> knightMoves = selection.getHighlights();

        assertEquals(Set.of(at(5, 2)), pawnMoves);
        assertEquals(Set.of(at(5, 2), at(6, 3)), knightMoves);
    }

    @Test
    public void inCheck_clickOnUnhighlightedSquare_doesNotMove() {
        play(at(6, 3), at(4, 3));
        play(at(1, 4), at(3, 4));
        play(at(7, 6), at(5, 5));
        play(at(0, 5), at(4, 1));

        play(at(6, 0), at(5, 0));

        assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)), board.getPiece(at(6, 0)));
        assertEquals(PieceColor.WHITE, turn.getCurrentColor());
    }

    @Test
    public void capture_exchangeOnD5_recordsBothCaptures() {
        play(at(6, 4), at(4, 4));
        play(at(1, 3), at(3, 3));
        play(at(4, 4), at(3, 3));
        play(at(0, 3), at(3, 3));

        assertEquals(1, turn.getCapturedBy(PieceColor.WHITE).size());
        assertEquals(1, turn.getCapturedBy(PieceColor.BLACK).size());
        assertEquals(Optional.of(new Piece(PieceType.QUEEN, PieceColor.BLACK)), board.getPiece(at(3, 3)));
    }

    @Test
    public void foolsMate_whiteHasNoLegalMoves() {
        play(at(6, 5), at(5, 5));
        play(at(1, 4), at(3, 4));
        play(at(6, 6), at(4, 6));
        play(at(0, 3), at(4, 7));

        assertEquals(0, countLegalMoves(PieceColor.WHITE));
    }

    @Test
    public void startingPosition_eachSideHasTwentyLegalMoves() {
        assertEquals(20, countLegalMoves(PieceColor.WHITE));
        assertEquals(20, countLegalMoves(PieceColor.BLACK));
    }

    private int countLegalMoves(PieceColor color) {
        int count = 0;
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = at(row, col);
                boolean own = board.getPiece(position).filter(piece -> piece.getColor() == color).isPresent();
                count += own ? rules.from(board, position).size() : 0;
            }
        }
        return count;
    }

    private void play(Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
