package domain;

import domain.piece.PieceColor;
import domain.piece.PieceType;

public interface PromotionChooser {
    PieceType choose(PieceColor color);
}
