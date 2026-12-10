package domain;

import domain.piece.PieceColor;

import java.util.Set;

public interface LegalMoves {
    Set<Position> from(Board board, Position position);

    default boolean hasAnyFor(Board board, PieceColor color) {
        return false;
    }
}
