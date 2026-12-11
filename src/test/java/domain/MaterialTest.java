package domain;

import org.junit.jupiter.api.Test;

import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class MaterialTest {
    @Test
    public void valueOf_pawn_isOne() {
        assertEquals(1, Material.valueOf(PAWN));
    }

    @Test
    public void valueOf_minorPieces_areThree() {
        assertEquals(3, Material.valueOf(KNIGHT));
        assertEquals(3, Material.valueOf(BISHOP));
    }

    @Test
    public void valueOf_rook_isFive() {
        assertEquals(5, Material.valueOf(ROOK));
    }

    @Test
    public void valueOf_queen_isNine() {
        assertEquals(9, Material.valueOf(QUEEN));
    }

    @Test
    public void valueOf_king_isZero() {
        assertEquals(0, Material.valueOf(KING));
    }

    @Test
    public void valueOf_nullType_throwsNullPointerException() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> Material.valueOf(null));

        assertEquals("type must not be null", exception.getMessage());
    }
}
