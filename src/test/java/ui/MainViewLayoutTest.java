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
            view.setSize(view.getPreferredSize());
            layOutTree(view);

            component(view, JButton.class, "resign-game").doClick(0);
            layOutTree(view);

            BoardView board = component(view, BoardView.class, "board");
            assertEquals(576, board.getWidth());
            assertEquals(576, board.getHeight());
        });
    }

    @Test
    public void constructor_gameInProgress_showsCurrentTurn() throws Exception {
        onEdt(() -> {
            MainView view = newView(new Game("Alice", "Bob"));

            assertTrue(component(view, JTextArea.class, "current-turn").isVisible());
        });
    }

    @Test
    public void resign_gameOver_hidesCurrentTurn() throws Exception {
        onEdt(() -> {
            MainView view = newView(new Game("Alice", "Bob"));

            component(view, JButton.class, "resign-game").doClick(0);

            assertFalse(component(view, JTextArea.class, "current-turn").isVisible());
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

    private static void layOutTree(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) {
                layOutTree((Container) child);
            }
        }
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
