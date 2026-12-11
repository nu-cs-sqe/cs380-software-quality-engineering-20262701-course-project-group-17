package ui;

import domain.*;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;


import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    @Test
    public void constructor_board_namesEverySquareByPosition() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(new Board());

            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    assertEquals(
                            "square-" + row + "-" + col,
                            square(view, row, col).getName());
                }
            }
        });
    }

    @Test
    public void constructor_board_displaysAlternatingSquareColors() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(new Board());
            Color first = square(view, 0, 0).getBackground();
            Color second = square(view, 0, 1).getBackground();

            assertNotEquals(first, second);
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    Color expected = (row + col) % 2 == 0 ? first : second;
                    assertEquals(expected, square(view, row, col).getBackground());
                }
            }
            assertTrue(square(view, 0, 0).isOpaque());
            assertFalse(square(view, 0, 0).isBorderPainted());
        });
    }

    @Test
    public void constructor_nullBoard_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new BoardView(null));

            assertEquals("board must not be null", exception.getMessage());
        });
    }

    @Test
    public void constructor_emptyBoard_displaysNoPieces() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(new Board());

            buttons(view).forEach(button -> assertEquals("", button.getText()));
        });
    }

    @ParameterizedTest
    @CsvSource({
        "KING, WHITE, ♔",
        "QUEEN, WHITE, ♕",
        "ROOK, WHITE, ♖",
        "BISHOP, WHITE, ♗",
        "KNIGHT, WHITE, ♘",
        "PAWN, WHITE, ♙",
        "KING, BLACK, ♚",
        "QUEEN, BLACK, ♛",
        "ROOK, BLACK, ♜",
        "BISHOP, BLACK, ♝",
        "KNIGHT, BLACK, ♞",
        "PAWN, BLACK, ♟"
    })
    public void constructor_piece_displaysUnicodeSymbol(
            PieceType type, PieceColor color, String symbol) throws Exception {
        onEdt(() -> {
            Board board = new Board();
            board.placePiece(new Position(3, 4), new Piece(type, color));

            BoardView view = new BoardView(board);

            assertEquals(symbol, square(view, 3, 4).getText());
        });
    }

    @Test
    public void constructor_standardBoard_displaysStandardStartingPosition()
            throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(Board.createStandard());

            assertEquals("♜♞♝♛♚♝♞♜", rowText(view, 0));
            assertEquals("♟♟♟♟♟♟♟♟", rowText(view, 1));
            assertEquals("", rowText(view, 2));
            assertEquals("", rowText(view, 3));
            assertEquals("", rowText(view, 4));
            assertEquals("", rowText(view, 5));
            assertEquals("♙♙♙♙♙♙♙♙", rowText(view, 6));
            assertEquals("♖♘♗♕♔♗♘♖", rowText(view, 7));
            assertEquals(
                    32L,
                    buttons(view)
                            .filter(button -> !button.getText().isEmpty())
                            .count());
        });
    }

    @Test
    public void click_square_notifiesWithPosition() throws Exception {
        onEdt(() -> {
            AtomicReference<Position> clicked = new AtomicReference<>();
            BoardView view = new BoardView(
                    new Board(), clicked::set);

            square(view, 3, 4).doClick(0);

            assertEquals(new Position(3, 4), clicked.get());
        });
    }

    @Test
    public void refresh_boardChanged_updatesPieces() throws Exception {
        onEdt(() -> {
            Board board = Board.createStandard();
            BoardView view = new BoardView(board);
            board.movePiece(
                    new Position(6, 4), new Position(4, 4));

            view.refresh(Set.of());

            assertEquals("", square(view, 6, 4).getText());
            assertEquals("♙", square(view, 4, 4).getText());
        });
    }

    @Test
    public void refresh_highlights_colorsOnlyThoseSquares() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(Board.createStandard());
            Color plainDark = square(view, 7, 4).getBackground();

            view.refresh(Set.of(new Position(7, 6)));

            assertEquals(BoardView.HIGHLIGHT_SQUARE, square(view, 7, 6).getBackground());
            assertEquals(plainDark, square(view, 7, 4).getBackground());
        });
    }

    @Test
    public void refresh_highlightsCleared_restoresSquareColors() throws Exception {
        onEdt(() -> {
            BoardView view = new BoardView(Board.createStandard());
            Color plainDark = square(view, 7, 4).getBackground();
            view.refresh(Set.of(new Position(7, 6)));

            view.refresh(Set.of());

            assertEquals(plainDark, square(view, 7, 6).getBackground());
        });
    }

    private static String rowText(Container root, int row) {
        StringBuilder text = new StringBuilder();
        for (int col = 0; col < 8; col++) {
            text.append(square(root, row, col).getText());
        }
        return text.toString();
    }

    private static JButton square(Container root, int row, int col) {
        return component(root, JButton.class, "square-" + row + "-" + col);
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
