package ui;

import domain.Position;
import domain.Turn;

import java.util.Objects;

final class BoardController {
    private final Turn turn;

    BoardController(Turn turn) {
        this.turn = Objects.requireNonNull(
                turn, "turn must not be null");
    }

    void click(Position position) {
        turn.click(position);
    }
}
