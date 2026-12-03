package domain;

import domain.piece.PieceColor;

public final class Player {
    private final String name;
    private final PieceColor color;

    public Player(String name, PieceColor color) {
        this.name = name;
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public PieceColor getColor() {
        return color;
    }
}