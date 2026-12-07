package ui;

import domain.*;
import domain.piece.*;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public final class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);

    public BoardView(Board board) {
        Board checkedBoard = Objects.requireNonNull(
                board, "board must not be null");
        setLayout(new GridLayout(
                Position.BOARD_SIZE, Position.BOARD_SIZE));
        addSquares(checkedBoard);
    }

    private void addSquares(Board board) {
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                Position position = new Position(row, col);
                add(createSquare(board, position));
            }
        }
    }

    private JButton createSquare(Board board, Position position) {
        JButton square = new JButton(pieceText(board, position));
        square.setName(squareName(position));
        square.setBackground(squareColor(position));
        square.setOpaque(true);
        square.setBorderPainted(false);
        return square;
    }

    private static String pieceText(Board board, Position position) {
        return board.getPiece(position)
                .map(BoardView::symbolFor)
                .orElse("");
    }

    private static String squareName(Position position) {
        return "square-" + position.getRow()
                + "-" + position.getCol();
    }

    private static Color squareColor(Position position) {
        if ((position.getRow() + position.getCol()) % 2 == 0) {
            return LIGHT_SQUARE;
        }
        return DARK_SQUARE;
    }

    private static String symbolFor(Piece piece) {
        if (piece.getColor() == PieceColor.WHITE) {
            return whiteSymbolFor(piece.getType());
        }
        return blackSymbolFor(piece.getType());
    }

    private static String whiteSymbolFor(PieceType type) {
        switch (type) {
            case KING:
                return "♔";
            case QUEEN:
                return "♕";
            case ROOK:
                return "♖";
            case BISHOP:
                return "♗";
            case KNIGHT:
                return "♘";
            case PAWN:
                return "♙";
            default:
                throw new IllegalArgumentException(
                        "unknown piece type: " + type);
        }
    }

    private static String blackSymbolFor(PieceType type) {
        switch (type) {
            case KING:
                return "♚";
            case QUEEN:
                return "♛";
            case ROOK:
                return "♜";
            case BISHOP:
                return "♝";
            case KNIGHT:
                return "♞";
            case PAWN:
                return "♟";
            default:
                throw new IllegalArgumentException(
                        "unknown piece type: " + type);
        }
    }
}
