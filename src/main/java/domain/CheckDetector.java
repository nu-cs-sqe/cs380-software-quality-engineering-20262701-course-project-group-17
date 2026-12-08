package domain;

import domain.move.PieceMoves;
import domain.piece.*;

import java.util.*;
import java.util.stream.*;

public final class CheckDetector {
    private final PieceMoves pieceMoves = new PieceMoves();

    public boolean isInCheck(Board board, PieceColor kingColor) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(kingColor, "kingColor must not be null");
        Position king = findKing(board, kingColor);
        return positions()
                .filter(position -> isOccupied(board, position))
                .anyMatch(position -> pieceMoves.from(board, position).contains(king));
    }

    private static Position findKing(Board board, PieceColor kingColor) {
        List<Position> kings = positions()
                .filter(position -> isKing(board, position, kingColor))
                .collect(Collectors.toList());
        if (kings.size() != 1) {
            throw invalidKingCount(kingColor);
        }
        return kings.get(0);
    }

    private static boolean isKing(Board board, Position position, PieceColor color) {
        return board.getPiece(position)
                .filter(piece -> piece.getColor() == color)
                .filter(piece -> piece.getType() == PieceType.KING)
                .isPresent();
    }

    private static IllegalArgumentException invalidKingCount(PieceColor kingColor) {
        return new IllegalArgumentException(
                "board must contain exactly one " + kingColor + " king");
    }

    private static boolean isOccupied(Board board, Position position) {
        return board.getPiece(position).isPresent();
    }

    private static Stream<Position> positions() {
        return IntStream.range(0, Position.BOARD_SIZE)
                .boxed()
                .flatMap(row -> IntStream.range(0, Position.BOARD_SIZE)
                        .mapToObj(col -> new Position(row, col)));
    }
}
