package domain;

import domain.piece.*;

public interface PromotionChooser {
    PieceType choose(PieceColor color);
}
