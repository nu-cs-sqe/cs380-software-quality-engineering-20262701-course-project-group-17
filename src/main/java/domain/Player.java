package domain;

import domain.piece.PieceColor;
import java.util.Objects;

public final class Player {
    private final String name;
    private final PieceColor color;
    private static final int MAX_NAME_LENGTH = 30;

    public Player(String name, PieceColor color) {
        String trimmedName = Objects.requireNonNull(name, "name must not be null").trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("name must not exceed 30 characters");
        }
        this.name = trimmedName;
        this.color = Objects.requireNonNull(color, "color must not be null");
    }

    public String getName() {
        return name;
    }

    public PieceColor getColor() {
        return color;
    }
}