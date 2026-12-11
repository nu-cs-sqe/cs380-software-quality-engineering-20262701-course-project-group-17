package domain;

import domain.piece.PieceType;

import java.util.*;

public final class Material {
    private static final Map<PieceType, Integer> VALUES = new EnumMap<>(Map.of(
            PieceType.PAWN, 1,
            PieceType.KNIGHT, 3,
            PieceType.BISHOP, 3,
            PieceType.ROOK, 5,
            PieceType.QUEEN, 9,
            PieceType.KING, 0));

    private Material() {
    }

    public static int valueOf(PieceType type) {
        return VALUES.get(Objects.requireNonNull(type, "type must not be null"));
    }
}
