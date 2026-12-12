package ui;

import domain.Game;
import domain.PromotionChooser;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class MainViewLayoutTest {
    private static final String LONG_NAME = "Maximilian Alexander Johnson";

    @Test
    public void constructor_newGame_prefersFullSizeBoard() throws Exception {
        onEdt(() -> {
            MainView view = newView(new Game("Alice", "Bob"));

            assertTrue(view.getPreferredSize().height >= 576);
            assertTrue(view.getPreferredSize().width >= 576 + 200);
        });
    }

    @Test
    public void resign_longGameOverText_keepsBoardSquareAndFullSize() throws Exception {
        onEdt(() -> {
            MainView view = newView(new Game(LONG_NAME, "Bob"));
            layOut(view);

            component(view, JButton.class, "resign-game").doClick(0);
            layOut(view);

            BoardView board = component(view, BoardView.class, "board");
            assertEquals(576, board.getWidth());
            assertEquals(576, board.getHeight());
        });
    }

    @Test
    public void clickSquare_ownPiece_highlightsSelectedSquare() throws Exception {
        onEdt(() -> {
            MainView view = newView(new Game("Alice", "Bob"));

            component(view, JButton.class, "square-6-4").doClick(0);

            assertEquals(BoardView.SELECTED_SQUARE, component(view, JButton.class, "square-6-4").getBackground());
        });
    }

    private static MainView newView(Game game) {
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
        return new MainView(messages, game, new AlwaysYesDialogs());
    }

    private static void layOut(MainView view) {
        view.setSize(view.getPreferredSize());
        view.invalidate();
        view.validate();
    }

    private static final class AlwaysYesDialogs implements GameDialogs {
        @Override
        public boolean confirmResignation(Component parent) {
            return true;
        }

        @Override
        public boolean acceptDraw(Component parent) {
            return true;
        }

        @Override
        public PromotionChooser promotionChooser(Component parent) {
            return color -> PieceType.QUEEN;
        }
    }
}
