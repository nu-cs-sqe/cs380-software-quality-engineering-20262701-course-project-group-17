package ui;

import domain.Game;
import domain.LegalMoves;
import domain.PieceSelection;
import domain.Turn;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.ListResourceBundle;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class GameStatsViewTest {
    @Test
    public void constructor_game_displaysWhitePlayerAndColor() throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertEquals(
                    "PLAYER Alice / LIGHT",
                    text(fixture.view, "white-player"));
        });
    }

    @Test
    public void constructor_game_displaysBlackPlayerAndColor() throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertEquals(
                    "PLAYER Bob / DARK",
                    text(fixture.view, "black-player"));
        });
    }

    @Test
    public void constructor_newTurn_displaysWhiteToMove() throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertEquals(
                    "MOVE Alice / LIGHT",
                    text(fixture.view, "current-turn"));
        });
    }

    private static Turn newTurn(Game game) {
        LegalMoves legalMoves = (board, position) -> Set.of();
        PieceSelection selection =
                new PieceSelection(game.getBoard(), legalMoves);
        return new Turn(game.getBoard(), selection);
    }

    private static String text(Container root, String name) {
        return component(root, JLabel.class, name).getText();
    }

    private static <T extends Component> T component(
            Container root, Class<T> type, String name) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(child -> name.equals(child.getName()))
                .findFirst()
                .orElseThrow(() ->
                        new AssertionError("missing component: " + name));
    }

    private static Stream<Component> descendants(Container root) {
        return Arrays.stream(root.getComponents())
                .flatMap(GameStatsViewTest::componentAndDescendants);
    }

    private static Stream<Component> componentAndDescendants(
            Component component) {
        Stream<Component> current = Stream.of(component);
        if (component instanceof Container) {
            return Stream.concat(
                    current, descendants((Container) component));
        }
        return current;
    }

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class Fixture {
        private final Game game = new Game("Alice", "Bob");
        private final Turn turn = newTurn(game);
        private final GameStatsView view =
                new GameStatsView(new TestMessages(), game, turn);
    }

    private static final class TestMessages extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                    {"game.player", "PLAYER {0} / {1}"},
                    {"game.color.white", "LIGHT"},
                    {"game.color.black", "DARK"},
                    {"game.currentTurn", "MOVE {0} / {1}"},
            };
        }
    }
}