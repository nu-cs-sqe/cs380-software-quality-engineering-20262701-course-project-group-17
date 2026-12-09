package domain;

import java.util.Objects;
import java.util.Set;

public final class SafeMoves implements LegalMoves {
    private final LegalMoves candidates;

    public SafeMoves(LegalMoves candidates) {
        this.candidates = Objects.requireNonNull(candidates, "candidates must not be null");
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        return candidates.from(board, position);
    }
}
