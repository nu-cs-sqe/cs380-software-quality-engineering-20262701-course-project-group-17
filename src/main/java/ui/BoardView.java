package ui;

import domain.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    static final Color HIGHLIGHT_SQUARE = new Color(130, 190, 110);
    static final Color SELECTED_SQUARE = new Color(246, 226, 110);
    private static final int SQUARE_SIZE = 72;
    private static final double PIECE_SCALE = 0.8;
    private static final Consumer<Position> IGNORE_CLICKS = position -> { };

    private final transient Board board;
    private final transient PieceImages pieceImages = new PieceImages();
    private int pieceSize = pieceSizeFor(SQUARE_SIZE);

    public BoardView(Board board) {
        this(board, IGNORE_CLICKS);
    }

    public BoardView(Board board, Consumer<Position> onSquareClicked) {
        this.board = Objects.requireNonNull(board, "board must not be null");
        Consumer<Position> checkedCallback =
                Objects.requireNonNull(onSquareClicked, "square click callback must not be null");
        setLayout(new GridLayout(Position.BOARD_SIZE, Position.BOARD_SIZE));
        setPreferredSize(new Dimension(Position.BOARD_SIZE * SQUARE_SIZE, Position.BOARD_SIZE * SQUARE_SIZE));
        addSquares(checkedCallback);
    }

    private void addSquares(Consumer<Position> onSquareClicked) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                add(createSquare(new Position(row, col), onSquareClicked));
            }
        }
    }

    private JButton createSquare(Position position, Consumer<Position> onSquareClicked) {
        JButton square = new JButton(pieceIcon(position));
        square.setName(squareName(position));
        square.setMargin(new Insets(0, 0, 0, 0));
        square.setFocusPainted(false);
        square.setBackground(squareColor(position));
        square.setOpaque(true);
        square.setBorderPainted(false);
        square.addActionListener(event -> onSquareClicked.accept(position));
        return square;
    }

    public void refresh(Set<Position> moveTargets, Optional<Position> selected) {
        forEachSquare((position, square) -> {
            square.setIcon(pieceIcon(position));
            square.setBackground(squareColor(position, moveTargets, selected));
        });
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int squareSize = Math.min(getWidth(), getHeight()) / Position.BOARD_SIZE;
        if (squareSize > 0 && pieceSizeFor(squareSize) != pieceSize) {
            pieceSize = pieceSizeFor(squareSize);
            forEachSquare((position, square) -> square.setIcon(pieceIcon(position)));
        }
    }

    private void forEachSquare(BiConsumer<Position, JButton> action) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                action.accept(position, square(position));
            }
        }
    }

    private JButton square(Position position) {
        int index = position.getRow() * Position.BOARD_SIZE + position.getCol();
        return (JButton) getComponent(index);
    }

    private Icon pieceIcon(Position position) {
        return board.getPiece(position)
                .map(piece -> pieceImages.iconFor(piece, pieceSize))
                .orElse(null);
    }

    private static int pieceSizeFor(int squareSize) {
        return (int) (squareSize * PIECE_SCALE);
    }

    private static String squareName(Position position) {
        return "square-" + position.getRow() + "-" + position.getCol();
    }

    private static Color squareColor(Position position, Set<Position> moveTargets, Optional<Position> selected) {
        if (selected.filter(position::equals).isPresent()) {
            return SELECTED_SQUARE;
        }
        if (moveTargets.contains(position)) {
            return HIGHLIGHT_SQUARE;
        }
        return squareColor(position);
    }

    private static Color squareColor(Position position) {
        if (isLightSquare(position)) {
            return LIGHT_SQUARE;
        }
        return DARK_SQUARE;
    }

    private static boolean isLightSquare(Position position) {
        return (position.getRow() + position.getCol()) % 2 == 0;
    }
}
