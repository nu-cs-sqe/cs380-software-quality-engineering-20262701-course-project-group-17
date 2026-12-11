package domain;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CapturedPiecesTest {
    private static final Piece BLACK_PAWN = new Piece(PieceType.PAWN, PieceColor.BLACK);
    private static final Piece WHITE_QUEEN = new Piece(PieceType.QUEEN, PieceColor.WHITE);
    private static final Piece BLACK_KNIGHT = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
    private static final Piece WHITE_ROOK = new Piece(PieceType.ROOK, PieceColor.WHITE);

    @Test
    public void getCapturedBy_nothingAdded_isEmpty() {
        CapturedPieces capturedPieces = new CapturedPieces();

        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.WHITE));
        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.BLACK));
    }

    @Test
    public void getCapturedBy_nullCapturer_throwsNullPointerException() {
        CapturedPieces capturedPieces = new CapturedPieces();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> capturedPieces.getCapturedBy(null));

        assertEquals("capturer must not be null", exception.getMessage());
    }

    @Test
    public void add_blackPiece_countsForWhite() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_PAWN);

        assertEquals(List.of(BLACK_PAWN), capturedPieces.getCapturedBy(PieceColor.WHITE));
    }

    @Test
    public void add_blackPiece_notCountedForBlack() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_PAWN);

        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.BLACK));
    }

    @Test
    public void add_whitePiece_countsForBlack() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(WHITE_QUEEN);

        assertEquals(List.of(WHITE_QUEEN), capturedPieces.getCapturedBy(PieceColor.BLACK));
        assertEquals(List.of(), capturedPieces.getCapturedBy(PieceColor.WHITE));
    }

    @Test
    public void add_piecesOfBothColors_keepsCaptureOrder() {
        CapturedPieces capturedPieces = new CapturedPieces();
        Piece blackKnight = new Piece(PieceType.KNIGHT, PieceColor.BLACK);

        capturedPieces.add(BLACK_PAWN);
        capturedPieces.add(WHITE_QUEEN);
        capturedPieces.add(blackKnight);

        assertEquals(List.of(BLACK_PAWN, blackKnight), capturedPieces.getCapturedBy(PieceColor.WHITE));
    }

    @Test
    public void add_twoEqualPieces_keepsBoth() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_PAWN);
        capturedPieces.add(new Piece(PieceType.PAWN, PieceColor.BLACK));

        assertEquals(2, capturedPieces.getCapturedBy(PieceColor.WHITE).size());
    }

    @Test
    public void add_nullPiece_throwsNullPointerException() {
        CapturedPieces capturedPieces = new CapturedPieces();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> capturedPieces.add(null));

        assertEquals("piece must not be null", exception.getMessage());
    }

    @Test
    public void getCapturedBy_returnedList_cannotBeChanged() {
        CapturedPieces capturedPieces = new CapturedPieces();
        capturedPieces.add(BLACK_PAWN);
        List<Piece> captured = capturedPieces.getCapturedBy(PieceColor.WHITE);

        assertThrows(UnsupportedOperationException.class, () -> captured.add(WHITE_QUEEN));
    }

    @Test
    public void getCapturedBy_listTakenEarlier_doesNotChange() {
        CapturedPieces capturedPieces = new CapturedPieces();
        List<Piece> capturedBefore = capturedPieces.getCapturedBy(PieceColor.WHITE);

        capturedPieces.add(BLACK_PAWN);

        assertEquals(List.of(), capturedBefore);
    }

    @Test
    public void getMaterialAdvantage_nothingCaptured_isEven() {
        CapturedPieces capturedPieces = new CapturedPieces();

        assertEquals(0, capturedPieces.getMaterialAdvantage(PieceColor.WHITE));
        assertEquals(0, capturedPieces.getMaterialAdvantage(PieceColor.BLACK));
    }

    @Test
    public void getMaterialAdvantage_whiteCapturesKnight_whiteAheadByThree() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_KNIGHT);

        assertEquals(3, capturedPieces.getMaterialAdvantage(PieceColor.WHITE));
        assertEquals(-3, capturedPieces.getMaterialAdvantage(PieceColor.BLACK));
    }

    @Test
    public void getMaterialAdvantage_blackCapturesMore_blackAhead() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_KNIGHT);
        capturedPieces.add(WHITE_ROOK);

        assertEquals(-2, capturedPieces.getMaterialAdvantage(PieceColor.WHITE));
        assertEquals(2, capturedPieces.getMaterialAdvantage(PieceColor.BLACK));
    }

    @Test
    public void getMaterialAdvantage_equalValueCaptured_isEven() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(BLACK_KNIGHT);
        capturedPieces.add(WHITE_ROOK);
        capturedPieces.add(BLACK_PAWN);
        capturedPieces.add(BLACK_PAWN);

        assertEquals(0, capturedPieces.getMaterialAdvantage(PieceColor.WHITE));
        assertEquals(0, capturedPieces.getMaterialAdvantage(PieceColor.BLACK));
    }

    @Test
    public void getMaterialAdvantage_nullColor_throwsNullPointerException() {
        CapturedPieces capturedPieces = new CapturedPieces();

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> capturedPieces.getMaterialAdvantage(null));

        assertEquals("color must not be null", exception.getMessage());
    }

    @Test
    public void getMaterialAdvantage_promotedPieceCaptured_countsAsPawn() {
        CapturedPieces capturedPieces = new CapturedPieces();

        capturedPieces.add(Piece.promoted(PieceType.QUEEN, PieceColor.WHITE));

        assertEquals(-1, capturedPieces.getMaterialAdvantage(PieceColor.WHITE));
        assertEquals(1, capturedPieces.getMaterialAdvantage(PieceColor.BLACK));
    }
}
