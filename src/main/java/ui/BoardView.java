package ui;

import domain.*;
import java.util.Objects;

import javax.swing.*;
import java.awt.*;

public final class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);

    public BoardView(Board board) {
        Objects.requireNonNull(board, "board must not be null");
        setLayout(new GridLayout(Position.BOARD_SIZE, Position.BOARD_SIZE));
        addSquares();
    }

    private void addSquares() {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                add(createSquare(position));
            }
        }
    }

    private JButton createSquare(Position position) {
        JButton square = new JButton();
        square.setName(squareName(position));
        square.setBackground(squareColor(position));
        square.setOpaque(true);
        square.setBorderPainted(false);
        return square;
    }

    private static Color squareColor(Position position) {
        if ((position.getRow() + position.getCol()) % 2 == 0) {
            return LIGHT_SQUARE;
        }
        return DARK_SQUARE;
    }

    private static String squareName(Position position) {
        return "square-" + position.getRow() + "-" + position.getCol();
    }
}
