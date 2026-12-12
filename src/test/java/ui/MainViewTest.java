package ui;

import domain.Board;
import domain.Game;
import org.junit.jupiter.api.Test;
import domain.Position;
import domain.PromotionChooser;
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

            assertEquals("♕", SwingFinder.pieceOn(square));
        });
    }

    @Test
    public void constructor_game_displaysItsPlayersAndTurn()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");
            MainView view =
                    new MainView(new TestMessages(), game);

            assertText(
                    view, "white-player",
                    "PLAYER Alice / LIGHT");
            assertText(
                    view, "black-player",
                    "PLAYER Bob / DARK");
            assertText(
                    view, "current-turn",
                    "MOVE Alice / LIGHT");
        });
    }

    @Test
    public void clickSquare_legalMove_movesPieceAndRefreshesBoard()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"));

            square(view, 6, 4).doClick(0);
            square(view, 4, 4).doClick(0);

            assertEquals("", SwingFinder.pieceOn(square(view, 6, 4)));
            assertEquals("♙", SwingFinder.pieceOn(square(view, 4, 4)));
        });
    }

    @Test
    public void clickSquare_legalMove_refreshesCurrentTurn()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"));

            square(view, 6, 4).doClick(0);
            square(view, 4, 4).doClick(0);

            assertText(
                    view, "current-turn", "MOVE Bob / DARK");
        });
    }

    @Test
    public void clickSquare_moveExposingKing_doesNotMovePiece()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), gameWithPinnedWhiteRook());

            square(view, 6, 4).doClick(0);
            square(view, 6, 3).doClick(0);

            assertEquals("♖", SwingFinder.pieceOn(square(view, 6, 4)));
            assertEquals("", SwingFinder.pieceOn(square(view, 6, 3)));
        });
    }

    @Test
    public void clickSquare_promotion_displaysChosenPiece() throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");
            Board board = game.getBoard();
            board.removePiece(at(0, 0));
            board.placePiece(at(1, 0), piece(PieceType.PAWN, PieceColor.WHITE));
            MainView view = new MainView(new TestMessages(), game, new TestDialogs(false, false));

            square(view, 1, 0).doClick(0);
            square(view, 0, 0).doClick(0);

            assertEquals("♘", SwingFinder.pieceOn(square(view, 0, 0)));
        });
    }

    @Test
    public void constructor_game_displaysEndGameControls()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"));

            assertButtonText(view, "resign-game", "RESIGN");
            assertButtonText(view, "offer-draw", "OFFER DRAW");
        });
    }

    @Test
    public void clickResign_confirmed_endsGame()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"),
                    new TestDialogs(true, false));

            component(
                    view, JButton.class, "resign-game").doClick(0);

            assertText(
                    view, "game-status",
                    "WIN Bob / DARK / gave-up");
        });
    }

    @Test
    public void clickResign_cancelled_keepsGamePlaying()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"),
                    new TestDialogs(false, false));

            component(
                    view, JButton.class, "resign-game").doClick(0);

            assertText(view, "game-status", "PLAYING");
        });
    }

    @Test
    public void clickResign_confirmed_disablesEndGameControls()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"),
                    new TestDialogs(true, false));
            JButton resign = component(
                    view, JButton.class, "resign-game");
            JButton draw = component(
                    view, JButton.class, "offer-draw");

            resign.doClick(0);

            assertFalse(resign.isEnabled());
            assertFalse(draw.isEnabled());
        });
    }

    @Test
    public void clickOfferDraw_accepted_endsGameAsDraw()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"),
                    new TestDialogs(false, true));

            component(
                    view, JButton.class, "offer-draw").doClick(0);

            assertText(view, "game-status", "DRAW agreed");
        });
    }

    @Test
    public void clickOfferDraw_declined_keepsGameActive()
            throws Exception {
        onEdt(() -> {
            MainView view = new MainView(
                    new TestMessages(), new Game("Alice", "Bob"),
                    new TestDialogs(false, false));
            JButton resign = component(
                    view, JButton.class, "resign-game");
            JButton draw = component(
                    view, JButton.class, "offer-draw");

            draw.doClick(0);

            assertText(view, "game-status", "PLAYING");
            assertTrue(resign.isEnabled());
            assertTrue(draw.isEnabled());
        });
    }

    private static JButton square(
            Container root, int row, int col) {
        return component(
                root, JButton.class,
                "square-" + row + "-" + col);
    }

    private static Game gameWithPinnedWhiteRook() {
        Game game = new Game("Alice", "Bob");
        Board board = game.getBoard();
        board.removePiece(at(1, 4));
        board.removePiece(at(6, 3));
        board.placePiece(
                at(0, 0), piece(PieceType.KING, PieceColor.BLACK));
        board.placePiece(
                at(0, 4), piece(PieceType.ROOK, PieceColor.BLACK));
        board.placePiece(
                at(6, 4), piece(PieceType.ROOK, PieceColor.WHITE));
        return game;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    private static Piece piece(PieceType type, PieceColor color) {
        return new Piece(type, color);
    }

    private static void assertText(
            Container root, String name, String expected) {
        assertEquals(
                expected,
                component(
                        root,
                        JTextArea.class,
                        name).getText());
    }

    private static void assertButtonText(
            Container root, String name, String expected) {
        assertEquals(
                expected,
                component(root, JButton.class, name).getText());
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

    private static final class TestDialogs
            implements GameDialogs {
        private final boolean confirmResignation;
        private final boolean acceptDraw;

        private TestDialogs(
                boolean confirmResignation, boolean acceptDraw) {
            this.confirmResignation = confirmResignation;
            this.acceptDraw = acceptDraw;
        }

        @Override
        public boolean confirmResignation(Component parent) {
            return confirmResignation;
        }

        @Override
        public boolean acceptDraw(Component parent) {
            return acceptDraw;
        }

        @Override
        public PromotionChooser promotionChooser(Component parent) {
            return color -> PieceType.KNIGHT;
        }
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
                    {"game.material.even", "EVEN"},
                    {"game.material.ahead", "AHEAD {0} / {1} / {2}"},
                    {"game.status.playing", "PLAYING"},
                    {"game.action.resign", "RESIGN"},
                    {"game.action.offerDraw", "OFFER DRAW"},
                    {"game.action.newGame", "NEW GAME"},
                    {"game.result.win", "WIN {0} / {1} / {2}"},
                    {"game.reason.resignation", "gave-up"},
                    {"game.result.draw", "DRAW {0}"},
                    {"game.reason.agreement", "agreed"},
            };
        }
    }
}
