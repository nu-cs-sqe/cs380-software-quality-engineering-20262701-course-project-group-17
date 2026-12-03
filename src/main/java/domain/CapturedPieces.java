package domain;

import domain.piece.Piece;
import domain.piece.PieceColor;

import java.util.List;
import java.util.Objects;

public class CapturedPieces {
    public List<Piece> getCapturedBy(PieceColor capturer) {
        Objects.requireNonNull(capturer, "capturer must not be null");
        return List.of();
    }
}
