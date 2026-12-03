package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
}
