package domain;

import org.junit.jupiter.api.Test;

import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class MaterialTest {
    @Test
    public void valueOf_pawn_isOne() {
        assertEquals(1, Material.valueOf(PAWN));
    }
}
