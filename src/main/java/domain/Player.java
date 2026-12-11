package domain;

import domain.piece.PieceColor;

import java.util.Objects;

public final class Player {
    private static final int MAX_NAME_LENGTH = 30;

    private final String name;
    private final PieceColor color;

    public Player(String name, PieceColor color) {
        this.name = requireValidName(name);
        this.color = Objects.requireNonNull(color, "color must not be null");
    }

    private static String requireValidName(String name) {
        String trimmedName = Objects.requireNonNull(name, "name must not be null").trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
        return trimmedName;
    }

    public String getName() {
        return name;
    }

    public PieceColor getColor() {
        return color;
    }
}
