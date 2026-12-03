package domain;

import domain.piece.PieceColor;

import java.util.Optional;

public final class GameResult {
    private final PieceColor winner;

    private GameResult(PieceColor winner) {
        this.winner = winner;
    }

    public static GameResult win(PieceColor winner, EndReason reason) {
        return new GameResult(winner);
    }

    public Optional<PieceColor> getWinner() {
        return Optional.of(winner);
    }
}
