package ui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.stream.Stream;

final class SwingFinder {
    private SwingFinder() {
    }

    static <T extends Component> T component(Container root, Class<T> type, String name) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(child -> name.equals(child.getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing component: " + name));
    }

    static JLabel labelFor(Container root, Component field) {
        return descendants(root)
                .filter(JLabel.class::isInstance)
                .map(JLabel.class::cast)
                .filter(label -> field.equals(label.getLabelFor()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing label for: " + field.getName()));
    }

    static String pieceOn(AbstractButton square) {
        Icon icon = square.getIcon();
        if (icon == null) {
            return "";
        }
        return ((ImageIcon) icon).getDescription();
    }

    static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static Stream<Component> descendants(Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(SwingFinder::componentAndDescendants);
    }

    private static Stream<Component> componentAndDescendants(Component component) {
        Stream<Component> current = Stream.of(component);
        if (component instanceof Container) {
            return Stream.concat(current, descendants((Container) component));
        }
        return current;
    }
}
