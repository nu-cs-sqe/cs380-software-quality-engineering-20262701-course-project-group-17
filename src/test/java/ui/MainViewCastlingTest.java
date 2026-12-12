package ui;

import domain.*;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class MainViewCastlingTest {
    private static final int WHITE_HOME_ROW = 7;
    private static final int KING_COLUMN = 4;

    @Test
    public void clickSquare_whiteKingsideCastle_movesKingAndRook() throws Exception {
        onEdt(() -> {
            MainView view = viewWithEmptySquares(5, 6);

            clickSquare(view, KING_COLUMN);
            clickSquare(view, 6);

            assertEquals("♔", squareText(view, 6));
            assertEquals("♖", squareText(view, 5));
            assertEquals("", squareText(view, KING_COLUMN));
            assertEquals("", squareText(view, 7));
        });
    }

    @Test
    public void clickSquare_whiteQueensideCastle_movesKingAndRook() throws Exception {
        onEdt(() -> {
            MainView view = viewWithEmptySquares(1, 2, 3);

            clickSquare(view, KING_COLUMN);
            clickSquare(view, 2);

            assertEquals("♔", squareText(view, 2));
            assertEquals("♖", squareText(view, 3));
            assertEquals("", squareText(view, KING_COLUMN));
            assertEquals("", squareText(view, 0));
        });
    }

    @Test
    public void clickSquare_kingThatCanCastle_highlightsCastlingSquare() throws Exception {
        onEdt(() -> {
            MainView view = viewWithEmptySquares(5, 6);

            clickSquare(view, KING_COLUMN);

            assertTrue(isHighlighted(view, 6));
            assertTrue(isHighlighted(view, 5));
        });
    }

    @Test
    public void clickSquare_castlingThroughCheck_isNotHighlighted() throws Exception {
        onEdt(() -> {
            Game game = gameWithEmptySquares(5, 6);
            game.getBoard().removePiece(new Position(6, 5));
            game.getBoard().placePiece(new Position(5, 5), new Piece(PieceType.ROOK, PieceColor.BLACK));
            MainView view = viewOf(game);

            clickSquare(view, KING_COLUMN);

            assertFalse(isHighlighted(view, 6));
            assertFalse(isHighlighted(view, 5));
        });
    }

    @Test
    public void clickSquare_afterCastling_clearsHighlights() throws Exception {
        onEdt(() -> {
            MainView view = viewWithEmptySquares(5, 6);

            clickSquare(view, KING_COLUMN);
            clickSquare(view, 6);

            assertFalse(isHighlighted(view, 6));
            assertFalse(isHighlighted(view, 5));
        });
    }

    private static MainView viewWithEmptySquares(int... homeRowColumns) {
        return viewOf(gameWithEmptySquares(homeRowColumns));
    }

    private static Game gameWithEmptySquares(int... homeRowColumns) {
        Game game = new Game("Alice", "Bob");
        for (int column : homeRowColumns) {
            game.getBoard().removePiece(new Position(WHITE_HOME_ROW, column));
        }
        return game;
    }

    private static MainView viewOf(Game game) {
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
        return new MainView(messages, game);
    }

    private static boolean isHighlighted(MainView view, int column) {
        return BoardView.HIGHLIGHT_SQUARE.equals(square(view, column).getBackground());
    }

    private static void clickSquare(MainView view, int column) {
        square(view, column).doClick(0);
    }

    private static String squareText(MainView view, int column) {
        return SwingFinder.pieceOn(square(view, column));
    }

    private static JButton square(MainView view, int column) {
        return component(view, JButton.class, "square-" + WHITE_HOME_ROW + "-" + column);
    }
}
