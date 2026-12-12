package ui;

import domain.*;
import domain.piece.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.function.Consumer;

public final class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    static final Color HIGHLIGHT_SQUARE = new Color(130, 190, 110);
    static final Color SELECTED_SQUARE = HIGHLIGHT_SQUARE;
    private static final Map<PieceType, String> WHITE_SYMBOLS = Map.of(
            PieceType.KING, "♔", PieceType.QUEEN, "♕", PieceType.ROOK, "♖",
            PieceType.BISHOP, "♗", PieceType.KNIGHT, "♘", PieceType.PAWN, "♙");
    private static final Map<PieceType, String> BLACK_SYMBOLS = Map.of(
            PieceType.KING, "♚", PieceType.QUEEN, "♛", PieceType.ROOK, "♜",
            PieceType.BISHOP, "♝", PieceType.KNIGHT, "♞", PieceType.PAWN, "♟");
    private static final Consumer<Position> IGNORE_CLICKS = position -> { };

    private final transient Board board;

    public BoardView(Board board) {
        this(board, IGNORE_CLICKS);
    }

    public BoardView(Board board, Consumer<Position> onSquareClicked) {
        this.board = Objects.requireNonNull(board, "board must not be null");
        Consumer<Position> checkedCallback =
                Objects.requireNonNull(onSquareClicked, "square click callback must not be null");
        setLayout(new GridLayout(Position.BOARD_SIZE, Position.BOARD_SIZE));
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
        JButton square = new JButton(pieceText(position));
        square.setName(squareName(position));
        square.setBackground(squareColor(position));
        square.setOpaque(true);
        square.setBorderPainted(false);
        square.addActionListener(event -> onSquareClicked.accept(position));
        return square;
    }

    public void refresh(Set<Position> highlights, Optional<Position> selected) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                JButton square = square(position);
                square.setText(pieceText(position));
                square.setBackground(highlights.contains(position) ? HIGHLIGHT_SQUARE : squareColor(position));
            }
        }
    }

    private JButton square(Position position) {
        int index = position.getRow() * Position.BOARD_SIZE + position.getCol();
        return (JButton) getComponent(index);
    }

    private String pieceText(Position position) {
        return board.getPiece(position)
                .map(BoardView::symbolFor)
                .orElse("");
    }

    private static String squareName(Position position) {
        return "square-" + position.getRow() + "-" + position.getCol();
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

    private static String symbolFor(Piece piece) {
        Map<PieceType, String> symbols = piece.getColor() == PieceColor.WHITE ? WHITE_SYMBOLS : BLACK_SYMBOLS;
        return symbols.get(piece.getType());
    }
}
