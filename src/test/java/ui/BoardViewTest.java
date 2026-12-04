package ui;

import domain.Board;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class BoardViewTest {
    @Test
    public void constructor_board_displaysEightByEightGrid() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(new Board());

            GridLayout layout = (GridLayout) view.getLayout();

            assertEquals(8, layout.getRows());
            assertEquals(8, layout.getColumns());
            assertEquals(64L, buttons(view).count());
        });
    }

    private static Stream<JButton> buttons(Container root) {
        return descendants(root)
                .filter(JButton.class::isInstance)
                .map(JButton.class::cast);
    }

    private static Stream<Component> descendants(Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(BoardViewTest::componentAndDescendants);
    }

    private static Stream<Component> componentAndDescendants(Component component) {
        Stream<Component> current = Stream.of(component);
        if (component instanceof Container) {
            return Stream.concat(current, descendants((Container) component));
        }
        return current;
    }

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }
}