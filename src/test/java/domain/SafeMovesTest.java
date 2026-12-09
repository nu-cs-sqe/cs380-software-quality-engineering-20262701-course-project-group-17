package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class SafeMovesTest {
    private final SafeMoves safeMoves = new SafeMoves(new PieceMoves()::from);

    @Test
    public void constructor_nullCandidates_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new SafeMoves(null));

        assertEquals("candidates must not be null", exception.getMessage());
    }

    @Test
    public void from_kingNotThreatened_keepsEveryCandidate() {
        Board board = Board.createStandard();

        assertEquals(Set.of(at(5, 4), at(4, 4)), safeMoves.from(board, at(6, 4)));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
