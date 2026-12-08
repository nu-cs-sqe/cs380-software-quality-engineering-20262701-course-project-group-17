package ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.ListResourceBundle;
import java.util.stream.Stream;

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
            };
        }
    }
}
