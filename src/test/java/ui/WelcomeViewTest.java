package ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;
import java.awt.*;
import java.util.stream.Stream;
import domain.Game;

import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;

public class WelcomeViewTest {

    @Test
    public void constructor_messages_displaysLocalizedTitle() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JLabel title = component(view, JLabel.class, "welcome-title");

            assertEquals("Chess", title.getText());
        });
    }

    @Test
    public void constructor_messages_displaysPlayerOneNameInput() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JTextField field = component(view, JTextField.class, "player-one-name");
            JLabel label = labelFor(view, field);

            assertEquals("", field.getText());
            assertEquals("Player 1 name (White)", label.getText());
        });
    }

    @Test
    public void constructor_messages_displaysPlayerTwoNameInput() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JTextField field = component(view, JTextField.class, "player-two-name");
            JLabel label = labelFor(view, field);

            assertEquals("", field.getText());
            assertEquals("Player 2 name (Black)", label.getText());
        });
    }

    @Test
    public void constructor_messages_displaysStartGameButton() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JButton button = component(view, JButton.class, "start-game");

            assertEquals("Start Game", button.getText());
        });
    }

    @Test
    public void constructor_newView_hidesValidationMessage() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JLabel error = component(view, JLabel.class, "validation-message");

            assertFalse(error.isVisible());
            assertEquals("", error.getText());
        });
    }

    @Test
    public void startGame_validNames_notifiesWithInitializedGame() throws Exception {
        onEdt(() -> {
            AtomicReference<Game> startedGame = new AtomicReference<>();
            WelcomeView view = new WelcomeView(new TestMessages(), startedGame::set);

            component(view, JTextField.class, "player-one-name").setText("  Alice  ");
            component(view, JTextField.class, "player-two-name").setText("  Bob  ");
            component(view, JButton.class, "start-game").doClick(0);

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
            WelcomeView view = new WelcomeView(new TestMessages(), game -> startCount.incrementAndGet());

            component(view, JTextField.class, "player-one-name").setText("   ");
            component(view, JTextField.class, "player-two-name").setText("Bob");
            component(view, JButton.class, "start-game").doClick(0);

            JLabel error = component(view, JLabel.class, "validation-message");
            assertEquals(0, startCount.get());
            assertTrue(error.isVisible());
            assertEquals("Enter both player names. Each name must contain 1 to 30 characters.", error.getText());
        });
    }

    @Test
    public void startGame_blankPlayerTwo_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = new WelcomeView(new TestMessages(), game -> startCount.incrementAndGet());

            component(view, JTextField.class, "player-one-name").setText("Alice");
            component(view, JTextField.class, "player-two-name").setText("   ");
            component(view, JButton.class, "start-game").doClick(0);

            JLabel error = component(view, JLabel.class, "validation-message");
            assertEquals(0, startCount.get());
            assertTrue(error.isVisible());
        });
    }

    @Test
    public void startGame_overlongPlayerOne_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = new WelcomeView(new TestMessages(), game -> startCount.incrementAndGet());

            component(view, JTextField.class, "player-one-name").setText("A".repeat(31));
            component(view, JTextField.class, "player-two-name").setText("Bob");
            component(view, JButton.class, "start-game").doClick(0);

            assertEquals(0, startCount.get());
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_overlongPlayerTwo_showsErrorWithoutStartingGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = new WelcomeView(new TestMessages(), game -> startCount.incrementAndGet());

            component(view, JTextField.class, "player-one-name").setText("Alice");
            component(view, JTextField.class, "player-two-name").setText("B".repeat(31));
            component(view, JButton.class, "start-game").doClick(0);

            assertEquals(0, startCount.get());
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void startGame_afterCorrectingName_clearsErrorAndStartsGame() throws Exception {
        onEdt(() -> {
            AtomicInteger startCount = new AtomicInteger();
            WelcomeView view = new WelcomeView(new TestMessages(), game -> startCount.incrementAndGet());

            component(view, JTextField.class, "player-one-name").setText("");
            component(view, JTextField.class, "player-two-name").setText("Bob");
            component(view, JButton.class, "start-game").doClick(0);
            assertTrue(component(view, JLabel.class, "validation-message").isVisible());

            component(view, JTextField.class, "player-one-name").setText("Alice");
            component(view, JButton.class, "start-game").doClick(0);

            assertEquals(1, startCount.get());
            assertFalse(component(view, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void constructor_nullMessages_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new WelcomeView(null, game -> {
                    }));

            assertEquals("messages must not be null", exception.getMessage());
        });
    }

    @Test
    public void constructor_nullCallback_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new WelcomeView(new TestMessages(), null));

            assertEquals("game started callback must not be null", exception.getMessage());
        });
    }

    @Test
    public void constructor_englishBundle_displaysEnglishText() throws Exception {
        onEdt(() -> {
            ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
            WelcomeView view = new WelcomeView(messages, game -> {
            });

            JLabel title = component(view, JLabel.class, "welcome-title");
            JButton start = component(view, JButton.class, "start-game");

            assertEquals("Chess", title.getText());
            assertEquals("Start Game", start.getText());
        });
    }

    @Test
    public void constructor_chineseBundle_displaysChineseText() throws Exception {
        onEdt(() -> {
            ResourceBundle messages =
                    ResourceBundle.getBundle("messages", Locale.SIMPLIFIED_CHINESE);
            WelcomeView view = new WelcomeView(messages, game -> {
            });

            JLabel title = component(view, JLabel.class, "welcome-title");
            JButton start = component(view, JButton.class, "start-game");

            assertEquals("国际象棋", title.getText());
            assertEquals("开始游戏", start.getText());
        });
    }



    private static <T extends Component> T component(
            Container root, Class<T> type, String name) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(child -> name.equals(child.getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing component: " + name));
    }

    private static Stream<Component> descendants(Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(WelcomeViewTest::componentAndDescendants);
    }

    private static Stream<Component> componentAndDescendants(Component component) {
        Stream<Component> current = Stream.of(component);
        if (component instanceof Container) {
            return Stream.concat(current, descendants((Container) component));
        }
        return current;
    }

    private static JLabel labelFor(Container root, JTextField field) {
        return descendants(root)
                .filter(JLabel.class::isInstance)
                .map(JLabel.class::cast)
                .filter(label -> field.equals(label.getLabelFor()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing field label"));
    }

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class TestMessages extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                    {"welcome.title", "Chess"},
                    {"welcome.playerOne", "Player 1 name (White)"},
                    {"welcome.playerTwo", "Player 2 name (Black)"},
                    {"welcome.start", "Start Game"},
                    {"welcome.error.invalidName",
                            "Enter both player names. Each name must contain 1 to 30 characters."}
            };
        }
    }


}