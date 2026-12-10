package ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.ListResourceBundle;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class MainTest {
    @Test
    public void createContent_newApplication_displaysWelcomeView()
            throws Exception {
        onEdt(() -> {
            JPanel content =
                    Main.createContent(new TestMessages());

            WelcomeView welcome =
                    descendant(content, WelcomeView.class);

            assertNotNull(welcome);
            assertFalse(
                    hasComponent(content, MainView.class));
        });
    }

    @Test
    public void createContent_validNames_displaysGameScreen()
            throws Exception {
        onEdt(() -> {
            JPanel content =
                    Main.createContent(new TestMessages());
            enterNamesAndStart(
                    content, "Alice", "Bob");

            MainView gameScreen =
                    descendant(content, MainView.class);

            assertEquals(
                    "PLAYER Alice / LIGHT",
                    labelText(gameScreen, "white-player"));
            assertEquals(
                    "♜",
                    buttonText(gameScreen, "square-0-0"));
            assertFalse(
                    hasComponent(content, WelcomeView.class));
        });
    }

    @Test
    public void createContent_invalidNames_keepsWelcomeScreen()
            throws Exception {
        onEdt(() -> {
            JPanel content =
                    Main.createContent(new TestMessages());
            WelcomeView original =
                    descendant(content, WelcomeView.class);

            enterNamesAndStart(
                    content, "   ", "Bob");

            assertSame(
                    original,
                    descendant(content, WelcomeView.class));
            assertFalse(
                    hasComponent(content, MainView.class));
            assertTrue(
                    isVisible(content, "validation-message"));
        });
    }

    @Test
    public void launch_action_runsOnEventDispatchThread()
            throws Exception {
        AtomicBoolean ranOnEdt =
                new AtomicBoolean();

        Main.launch(() -> ranOnEdt.set(
                SwingUtilities.isEventDispatchThread()));

        SwingUtilities.invokeAndWait(
                () -> assertTrue(ranOnEdt.get()));
    }

    private static String labelText(
            Container root, String name) {
        return component(
                root,
                JLabel.class,
                name).getText();
    }

    private static String buttonText(
            Container root, String name) {
        return component(
                root,
                JButton.class,
                name).getText();
    }

    private static boolean isVisible(
            Container root, String name) {
        return component(
                root,
                JLabel.class,
                name).isVisible();
    }

    private static void enterNamesAndStart(
            Container root,
            String playerOne,
            String playerTwo) {
        component(
                root,
                JTextField.class,
                "player-one-name").setText(playerOne);
        component(
                root,
                JTextField.class,
                "player-two-name").setText(playerTwo);
        component(
                root,
                JButton.class,
                "start-game").doClick(0);
    }

    private static <T extends Component> T component(
            Container root,
            Class<T> type,
            String name) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(child ->
                        name.equals(child.getName()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "missing component: " + name));
    }

    private static <T extends Component> T descendant(
            Container root, Class<T> type) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "missing component: "
                                        + type.getSimpleName()));
    }

    private static boolean hasComponent(
            Container root,
            Class<? extends Component> type) {
        return descendants(root)
                .anyMatch(type::isInstance);
    }

    private static Stream<Component> descendants(
            Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(
                        MainTest::componentAndDescendants);
    }

    private static Stream<Component> componentAndDescendants(
            Component component) {
        Stream<Component> current = Stream.of(component);
        if (component instanceof Container) {
            return Stream.concat(
                    current,
                    descendants((Container) component));
        }
        return current;
    }

    private static void onEdt(Runnable action)
            throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class TestMessages
            extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                    {"welcome.title", "Chess"},
                    {"welcome.playerOne",
                        "Player 1 name (White)"},
                    {"welcome.playerTwo",
                        "Player 2 name (Black)"},
                    {"welcome.start", "Start Game"},
                    {"welcome.error.invalidName",
                        "Invalid names"},
                    {"game.player", "PLAYER {0} / {1}"},
                    {"game.color.white", "LIGHT"},
                    {"game.color.black", "DARK"},
                    {"game.currentTurn", "MOVE {0} / {1}"},
                    {"game.captured", "TAKEN {0} / {1}"},
                    {"game.none", "nothing"},
                    {"game.status.playing", "PLAYING"},
                    {"game.action.resign", "RESIGN"},
                    {"game.action.offerDraw", "OFFER DRAW"},
            };
        }
    }
}
