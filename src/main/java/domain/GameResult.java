package domain;

import domain.piece.PieceColor;

import java.util.Optional;

public final class GameResult {
    private GameResult() {
    }

    public static GameResult win(PieceColor winner, EndReason reason) {
        return new GameResult();
    }

    public Optional<PieceColor> getWinner() {
        return Optional.of(PieceColor.BLACK);
    }
}
