package domain;

import domain.piece.PieceColor;

import java.util.Objects;
import java.util.Optional;

public final class GameResult {
    private final PieceColor winner;
    private final EndReason reason;

    private GameResult(PieceColor winner, EndReason reason) {
        this.winner = winner;
        this.reason = Objects.requireNonNull(reason, "reason must not be null");
    }

    public static GameResult win(PieceColor winner, EndReason reason) {
        return new GameResult(Objects.requireNonNull(winner, "winner must not be null"), reason);
    }

    public static GameResult draw(EndReason reason) {
        return new GameResult(null, reason);
    }

    public Optional<PieceColor> getWinner() {
        return Optional.ofNullable(winner);
    }

    public EndReason getReason() {
        return reason;
    }
}
