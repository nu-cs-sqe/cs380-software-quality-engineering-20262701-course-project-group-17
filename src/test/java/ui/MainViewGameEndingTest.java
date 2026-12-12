package ui;

import domain.Board;
import domain.Game;
import domain.Position;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JTextArea;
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

            assertEquals("Bob (Black) wins by checkmate.", named(view, "game-status", JTextArea.class).getText());
            assertFalse(named(view, "current-turn", JTextArea.class).isVisible());
            assertFalse(named(view, "resign-game", JButton.class).isEnabled());
            assertFalse(named(view, "offer-draw", JButton.class).isEnabled());
        });
    }

    @Test
    public void clickSquare_stalemate_displaysDraw() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.ENGLISH);
            MainView view = new MainView(messages, gameApproachingStalemate());

            clickSquare(view, 3, 2);
            clickSquare(view, 2, 1);

            assertEquals("Draw by stalemate.", named(view, "game-status", JTextArea.class).getText());
        });
    }

    private static Game gameApproachingStalemate() {
        Game game = new Game("Alice", "Bob");
        Board board = game.getBoard();
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                board.removePiece(new Position(row, col));
            }
        }
        board.placePiece(new Position(0, 0), new Piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(new Position(2, 2), new Piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(new Position(3, 2), new Piece(PieceType.QUEEN, PieceColor.WHITE));
        return game;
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
