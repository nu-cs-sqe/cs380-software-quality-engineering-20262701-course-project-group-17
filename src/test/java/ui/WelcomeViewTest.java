package ui;

import domain.Game;
import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.util.concurrent.atomic.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static ui.SwingFinder.*;

public class WelcomeViewTest {
    private static final String ENGLISH_ERROR =
            "Enter both player names. Each name must contain 1 to 30 characters.";

    @Test
    public void constructor_languages_displaysLocalizedTitle() throws Exception {
        onEdt(() -> {
            WelcomeView view = newView();

            JLabel title = component(view, JLabel.class, "welcome-title");

            assertEquals("Chess", title.getText());
        });
    }

    @Test
    public void constructor_languages_displaysPlayerOneNameInput() throws Exception {
        onEdt(() -> {
            WelcomeView view = newView();

            JTextField field = component(view, JTextField.class, "player-one-name");
            JLabel label = labelFor(view, field);

            assertEquals("", field.getText());
            assertEquals("Player 1 name (White)", label.getText());
        });
    }

    @Test
    public void constructor_languages_displaysPlayerTwoNameInput() throws Exception {
        onEdt(() -> {
            WelcomeView view = newView();

            JTextField field = component(view, JTextField.class, "player-two-name");
            JLabel label = labelFor(view, field);

            assertEquals("", field.getText());
            assertEquals("Player 2 name (Black)", label.getText());
        });
    }

    @Test
    public void constructor_languages_displaysStartGameButton() throws Exception {
        onEdt(() -> {
            WelcomeView view = newView();

            JButton button = component(view, JButton.class, "start-game");

            assertEquals("Start Game", button.getText());
        });
    }

    @Test
    public void constructor_newView_hidesValidationMessage() throws Exception {
        onEdt(() -> {
            WelcomeView view = newView();

            JLabel error = component(view, JLabel.class, "validation-message");

            assertFalse(error.isVisible());
            assertEquals("", error.getText());
        });
    }

    @Test
    public void startGame_validNames_notifiesWithInitializedGame() throws Exception {
        onEdt(() -> {
            AtomicReference<Game> startedGame = new AtomicReference<>();
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> startedGame.set(game));

            enterNamesAndStart(view, "  Alice  ", "  Bob  ");

            Game game = startedGame.get();
            assertNotNull(game);
            assertEquals("Alice", game.getWhitePlayer().getName());
            assertEquals("Bob", game.getBlackPlayer().getName());
        });
    }

    @Test
    public void startGame_blankPlayerOne_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = countingView(startCount);

            enterNamesAndStart(view, "   ", "Bob");

            JLabel error = component(view, JLabel.class, "validation-message");
            assertEquals(0, startCount.get());
            assertTrue(error.isVisible());
            assertEquals(ENGLISH_ERROR, error.getText());
        });
    }

    @Test
    public void startGame_blankPlayerTwo_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = countingView(startCount);

            enterNamesAndStart(view, "Alice", "   ");

            assertEquals(0, startCount.get());
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_overlongPlayerOne_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = countingView(startCount);

            enterNamesAndStart(view, "A".repeat(31), "Bob");

            assertEquals(0, startCount.get());
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_overlongPlayerTwo_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = countingView(startCount);

            enterNamesAndStart(view, "Alice", "B".repeat(31));

            assertEquals(0, startCount.get());
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_afterCorrectingName_clearsErrorAndStartsGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = countingView(startCount);

            enterNamesAndStart(view, "", "Bob");
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());

            enterNamesAndStart(view, "Alice", "Bob");

            assertEquals(1, startCount.get());
            assertFalse(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_errorInPackedWindow_growsWindowToShowWholeForm() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display to create a window");
        onEdt(() -> {
            JFrame frame = new JFrame("Chess");
            try {
                WelcomeView view = newView();
                frame.setContentPane(view);
                frame.pack();

                enterNamesAndStart(view, "", "");

                Dimension needed = view.getPreferredSize();
                assertTrue(view.getWidth() >= needed.width, "window too narrow for the error");
                assertTrue(view.getHeight() >= needed.height, "window too short for the form");
            } finally {
                frame.dispose();
            }
        });
    }

    private static WelcomeView newView() {
        return new WelcomeView(Languages.standard(), (game, messages) -> {
        });
    }

    private static WelcomeView countingView(AtomicInteger startCount) {
        return new WelcomeView(Languages.standard(), (game, messages) -> startCount.incrementAndGet());
    }

    private static void enterNamesAndStart(WelcomeView view, String playerOne, String playerTwo) {
        component(view, JTextField.class, "player-one-name").setText(playerOne);
        component(view, JTextField.class, "player-two-name").setText(playerTwo);
        component(view, JButton.class, "start-game").doClick(0);
    }
}
