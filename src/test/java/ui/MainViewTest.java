package ui;

import domain.Game;
import org.junit.jupiter.api.Test;
import domain.Position;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import java.awt.*;
import java.util.Arrays;
import java.util.stream.Stream;
import javax.swing.*;
import java.util.ListResourceBundle;

import static org.junit.jupiter.api.Assertions.*;


public class MainViewTest {
    @Test
    public void constructor_nullMessages_throwsNullPointerException()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");

            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new MainView(null, game));

            assertEquals(
                    "messages must not be null",
                    exception.getMessage());
        });
    }

    @Test
    public void constructor_nullGame_throwsNullPointerException()
            throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new MainView(new TestMessages(), null));

            assertEquals(
                    "game must not be null",
                    exception.getMessage());
        });
    }

    @Test
    public void constructor_game_displaysItsBoard()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");
            game.getBoard().placePiece(
                    new Position(3, 4),
                    new Piece(
                            PieceType.QUEEN,
                            PieceColor.WHITE));

            MainView view =
                    new MainView(new TestMessages(), game);

            JButton square = component(
                    view, JButton.class, "square-3-4");

            assertEquals("♕", square.getText());
        });
    }

    @Test
    public void constructor_game_displaysItsPlayersAndTurn()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");

            MainView view =
                    new MainView(new TestMessages(), game);

            assertEquals(
                    "PLAYER Alice / LIGHT",
                    component(
                            view,
                            JLabel.class,
                            "white-player").getText());
            assertEquals(
                    "PLAYER Bob / DARK",
                    component(
                            view,
                            JLabel.class,
                            "black-player").getText());
            assertEquals(
                    "MOVE Alice / LIGHT",
                    component(
                            view,
                            JLabel.class,
                            "current-turn").getText());
        });
    }

    private static <T extends Component> T component(
            Container root, Class<T> type, String name) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(child -> name.equals(child.getName()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError(
                                "missing component: " + name));
    }

    private static Stream<Component> descendants(
            Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(
                        MainViewTest::componentAndDescendants);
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

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class TestMessages
            extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                    {"game.player", "PLAYER {0} / {1}"},
                    {"game.color.white", "LIGHT"},
                    {"game.color.black", "DARK"},
                    {"game.currentTurn", "MOVE {0} / {1}"},
                    {"game.captured", "TAKEN {0} / {1}"},
                    {"game.none", "nothing"},
                    {"game.status.playing", "PLAYING"},
            };
        }
    }
}
