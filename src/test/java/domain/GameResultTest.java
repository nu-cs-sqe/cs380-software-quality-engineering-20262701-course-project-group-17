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
}
