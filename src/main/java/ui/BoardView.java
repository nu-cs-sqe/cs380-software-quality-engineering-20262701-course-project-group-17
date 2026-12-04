package ui;

import domain.*;

import javax.swing.*;
import java.awt.*;

public final class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;

    public BoardView(Board board) {
        setLayout(new GridLayout(Position.BOARD_SIZE, Position.BOARD_SIZE));
        addSquares();
    }

    private void addSquares() {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                add(new JButton());
            }
        }
    }
}
