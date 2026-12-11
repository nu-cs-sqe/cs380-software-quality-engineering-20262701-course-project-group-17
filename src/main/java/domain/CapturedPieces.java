package domain;

import domain.piece.*;

import java.util.*;
import java.util.stream.Collectors;

public class CapturedPieces {
    private final List<Piece> pieces = new ArrayList<>();

    public void add(Piece piece) {
        pieces.add(Objects.requireNonNull(piece, "piece must not be null"));
    }

    public List<Piece> getCapturedBy(PieceColor capturer) {
        Objects.requireNonNull(capturer, "capturer must not be null");
        return pieces.stream()
                .filter(piece -> piece.getColor() != capturer)
                .collect(Collectors.toUnmodifiableList());
    }

    public int getMaterialAdvantage(PieceColor color) {
        Objects.requireNonNull(color, "color must not be null");
        return materialCapturedBy(color) - materialCapturedBy(opponentOf(color));
    }

    private int materialCapturedBy(PieceColor capturer) {
        return getCapturedBy(capturer).stream()
                .mapToInt(piece -> Material.valueOf(scoredType(piece)))
                .sum();
    }

    private static PieceType scoredType(Piece piece) {
        return piece.isPromoted() ? PieceType.PAWN : piece.getType();
    }

    private static PieceColor opponentOf(PieceColor color) {
        return color == PieceColor.WHITE ? PieceColor.BLACK : PieceColor.WHITE;
    }
}
