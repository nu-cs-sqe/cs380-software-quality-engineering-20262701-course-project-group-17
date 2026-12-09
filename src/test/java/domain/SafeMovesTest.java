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
}
