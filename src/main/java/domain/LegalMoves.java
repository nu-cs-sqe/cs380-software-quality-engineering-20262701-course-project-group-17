package domain;

import domain.piece.PieceColor;

import java.util.Objects;
import java.util.Set;

public interface LegalMoves {
    Set<Position> from(Board board, Position position);

    default boolean hasAnyFor(Board board, PieceColor color) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(color, "color must not be null");
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                boolean hasMove = board.getPiece(position)
                        .filter(piece -> piece.getColor() == color)
                        .map(piece -> !from(board, position).isEmpty())
                        .orElse(false);
                if (hasMove) {
                    return true;
                }
            }
        }
        return false;
    }
}
