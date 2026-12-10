package domain.move;

import domain.*;

import java.util.*;

public final class CastlingMoves implements LegalMoves {
    private final LegalMoves candidates;

    public CastlingMoves(LegalMoves candidates) {
        this.candidates = Objects.requireNonNull(candidates, "candidates must not be null");
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        return Set.copyOf(candidates.from(board, position));
    }
}
