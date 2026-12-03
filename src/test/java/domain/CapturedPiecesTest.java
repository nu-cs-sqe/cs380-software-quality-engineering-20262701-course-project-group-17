package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CapturedPiecesTest {
    private static final Piece BLACK_PAWN = new Piece(PieceType.PAWN, PieceColor.BLACK);

    @Test
    public void getCapturedBy_nothingAdded_isEmpty() {
        CapturedPieces capturedPieces = new CapturedPieces();

        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.WHITE));
        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.BLACK));
    }
}
