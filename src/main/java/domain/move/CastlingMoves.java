package domain.move;

import domain.*;

import java.util.Set;

public final class CastlingMoves implements LegalMoves {
    private final LegalMoves candidates;

    public CastlingMoves(LegalMoves candidates) {
        this.candidates = candidates;
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        return Set.copyOf(candidates.from(board, position));
    }
}
