package ui;

import domain.Game;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class MainViewGameEndingTest {
    @Test
    public void clickSquare_foolsMate_displaysWinnerAndDisablesControls() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
            MainView view = new MainView(messages, new Game("Alice", "Bob"));

            clickSquare(view, 6, 5);
            clickSquare(view, 5, 5);
            clickSquare(view, 1, 4);
            clickSquare(view, 3, 4);
            clickSquare(view, 6, 6);
            clickSquare(view, 4, 6);
            clickSquare(view, 0, 3);
            clickSquare(view, 4, 7);

            assertEquals("Bob (Black) wins by checkmate.", named(view, "game-status", JLabel.class).getText());
            assertFalse(named(view, "resign-game", JButton.class).isEnabled());
            assertFalse(named(view, "offer-draw", JButton.class).isEnabled());
        });
    }

    private static void clickSquare(MainView view, int row, int col) {
        named(view, "square-" + row + "-" + col, JButton.class).doClick(0);
    }

    private static <T extends Component> T named(Component root, String name, Class<T> type) {
        return componentTree(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(component -> name.equals(component.getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing component: " + name));
    }

    private static Stream<Component> componentTree(Component component) {
        if (component instanceof Container) {
            return Stream.concat(
                    Stream.of(component),
                    Arrays.stream(((Container) component).getComponents())
                            .flatMap(MainViewGameEndingTest::componentTree));
        }
        return Stream.of(component);
    }
}
