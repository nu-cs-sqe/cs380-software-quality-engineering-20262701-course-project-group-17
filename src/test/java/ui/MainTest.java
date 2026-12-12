package ui;

import domain.Position;
import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class MainTest {
    @Test
    public void createContent_validNames_displaysGameScreen() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            enterNamesAndStart(content, "Alice", "Bob");

            assertEquals("Alice (White)", component(content, JTextArea.class, "white-player").getText());
            assertEquals("♜", pieceOn(component(content, JButton.class, "square-0-0")));
            assertFalse(isShowing(content, WelcomeView.class));
        });
    }

    @Test
    public void createContent_invalidNames_keepsWelcomeScreen() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            enterNamesAndStart(content, "   ", "Bob");

            assertTrue(isShowing(content, WelcomeView.class));
            assertFalse(isShowing(content, MainView.class));
            assertTrue(component(content, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void createContent_newGameAfterMoves_restoresStartingPositionAndWhiteTurn() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());
            enterNamesAndStart(content, "Alice", "Bob");
            move(content, at(6, 4), at(4, 4));
            move(content, at(1, 4), at(3, 4));

            clickNewGame(content);

            assertEquals("♙", pieceOn(square(content, 6, 4)));
            assertEquals("", pieceOn(square(content, 4, 4)));
            assertEquals("♟", pieceOn(square(content, 1, 4)));
            assertEquals("Turn: Alice (White)", component(content, JTextArea.class, "current-turn").getText());
        });
    }

    @Test
    public void createContent_newGameAfterCheckmate_clearsResultAndAllowsMoves() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());
            enterNamesAndStart(content, "Alice", "Bob");
            playFoolsMate(content);

            clickNewGame(content);
            move(content, at(6, 4), at(4, 4));

            assertEquals("Game in progress", component(content, JTextArea.class, "game-status").getText());
            assertTrue(component(content, JButton.class, "resign-game").isEnabled());
            assertTrue(component(content, JButton.class, "offer-draw").isEnabled());
            assertEquals("♙", pieceOn(square(content, 4, 4)));
        });
    }

    @Test
    public void createContent_newGameWithPieceSelected_clearsHighlights() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());
            enterNamesAndStart(content, "Alice", "Bob");
            square(content, 6, 4).doClick(0);

            clickNewGame(content);

            assertNotEquals(BoardView.HIGHLIGHT_SQUARE, square(content, 5, 4).getBackground());
            assertNotEquals(BoardView.HIGHLIGHT_SQUARE, square(content, 4, 4).getBackground());
        });
    }

    @Test
    public void launch_action_runsOnEventDispatchThread() throws Exception {
        AtomicBoolean ranOnEdt = new AtomicBoolean();

        Main.launch(() -> ranOnEdt.set(SwingUtilities.isEventDispatchThread()));

        SwingUtilities.invokeAndWait(() -> assertTrue(ranOnEdt.get()));
    }

    private static void enterNamesAndStart(JPanel content, String playerOne, String playerTwo) {
        component(content, JTextField.class, "player-one-name").setText(playerOne);
        component(content, JTextField.class, "player-two-name").setText(playerTwo);
        component(content, JButton.class, "start-game").doClick(0);
    }

    private static void playFoolsMate(JPanel content) {
        move(content, at(6, 5), at(5, 5));
        move(content, at(1, 4), at(3, 4));
        move(content, at(6, 6), at(4, 6));
        move(content, at(0, 3), at(4, 7));
    }

    private static void move(JPanel content, Position from, Position to) {
        square(content, from.getRow(), from.getCol()).doClick(0);
        square(content, to.getRow(), to.getCol()).doClick(0);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    private static void clickNewGame(JPanel content) {
        component(content, JButton.class, "new-game").doClick(0);
    }

    private static JButton square(JPanel content, int row, int col) {
        return component(content, JButton.class, "square-" + row + "-" + col);
    }

    private static boolean isShowing(JPanel content, Class<?> type) {
        return content.getComponentCount() > 0 && type.isInstance(content.getComponent(0));
    }
}
