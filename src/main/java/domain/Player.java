package domain;

import domain.piece.PieceColor;

public final class Player {
    private final String name;
    private final PieceColor color;
    private static final int MAX_NAME_LENGTH = 30;

    public Player(String name, PieceColor color) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("name must not exceed 30 characters");
        }
        this.name = name.trim();
        this.color = color;
    }

    public String getName() {
        return name;
    }

    public PieceColor getColor() {
        return color;
    }
}