package ui;

import domain.*;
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

    private static MainView viewWithEmptySquares(int... homeRowColumns) {
        Game game = new Game("Alice", "Bob");
        for (int column : homeRowColumns) {
            game.getBoard().removePiece(new Position(WHITE_HOME_ROW, column));
        }
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
        return new MainView(messages, game);
    }

    private static void clickSquare(MainView view, int column) {
        square(view, column).doClick(0);
    }

    private static String squareText(MainView view, int column) {
        return square(view, column).getText();
    }

    private static JButton square(MainView view, int column) {
        return component(view, JButton.class, "square-" + WHITE_HOME_ROW + "-" + column);
    }
}
