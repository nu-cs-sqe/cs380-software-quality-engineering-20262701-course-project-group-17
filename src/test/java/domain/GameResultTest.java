package domain;

import domain.piece.PieceColor;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class GameResultTest {
    @Test
    public void win_black_hasBlackWinner() {
        GameResult result = GameResult.win(PieceColor.BLACK, EndReason.RESIGNATION);

        assertEquals(Optional.of(PieceColor.BLACK), result.getWinner());
    }

    @Test
    public void win_white_hasWhiteWinner() {
        GameResult result = GameResult.win(PieceColor.WHITE, EndReason.RESIGNATION);

        assertEquals(Optional.of(PieceColor.WHITE), result.getWinner());
    }

    @Test
    public void win_resignation_hasResignationReason() {
        GameResult result = GameResult.win(PieceColor.BLACK, EndReason.RESIGNATION);

        assertEquals(EndReason.RESIGNATION, result.getReason());
    }

    @Test
    public void win_checkmate_hasCheckmateReason() {
        GameResult result = GameResult.win(PieceColor.BLACK, EndReason.CHECKMATE);

        assertEquals(EndReason.CHECKMATE, result.getReason());
    }

    @Test
    public void win_nullWinner_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> GameResult.win(null, EndReason.RESIGNATION));

        assertEquals("winner must not be null", exception.getMessage());
    }

    @Test
    public void win_nullReason_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> GameResult.win(PieceColor.WHITE, null));

        assertEquals("reason must not be null", exception.getMessage());
    }

    @Test
    public void draw_agreement_hasNoWinner() {
        GameResult result = GameResult.draw(EndReason.AGREEMENT);

        assertEquals(Optional.empty(), result.getWinner());
    }

    @Test
    public void draw_agreement_hasAgreementReason() {
        GameResult result = GameResult.draw(EndReason.AGREEMENT);

        assertEquals(EndReason.AGREEMENT, result.getReason());
    }

    @Test
    public void draw_stalemate_hasStalemateReason() {
        GameResult result = GameResult.draw(EndReason.STALEMATE);

        assertEquals(EndReason.STALEMATE, result.getReason());
    }

    @Test
    public void draw_stalemate_hasNoWinner() {
        GameResult result = GameResult.draw(EndReason.STALEMATE);

        assertEquals(Optional.empty(), result.getWinner());
    }

    @Test
    public void draw_nullReason_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> GameResult.draw(null));

        assertEquals("reason must not be null", exception.getMessage());
    }
}
