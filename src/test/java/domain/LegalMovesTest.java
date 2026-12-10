package domain;

import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class LegalMovesTest {
    @Test
    public void hasAnyFor_noOwnPiece_returnsFalse() {
        LegalMoves legalMoves = (board, position) -> Set.of();

        assertFalse(legalMoves.hasAnyFor(new Board(), PieceColor.WHITE));
    }
}
