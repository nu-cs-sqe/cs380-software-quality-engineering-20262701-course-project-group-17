package ui;

import domain.*;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class GameStatsViewTest {
    private static final Position WHITE_PAWN = new Position(6, 4);
    private static final Position WHITE_PAWN_TARGET = new Position(4, 4);
    private static final Position BLACK_PAWN = new Position(1, 3);
    private static final Position CAPTURE_SQUARE = new Position(3, 3);
    private static final Position BLACK_QUEEN = new Position(0, 3);
    private static final Position BLACK_ROOK = new Position(0, 0);
    private static final Position CHECKING_ROOK = new Position(5, 4);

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

    @Test
    public void refresh_afterWhiteMoves_displaysBlackToMove()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            playWhiteMove(fixture.turn);

            fixture.view.refresh();

            assertEquals(
                    "MOVE Bob / DARK",
                    text(fixture.view, "current-turn"));
        });
    }

    @Test
    public void constructor_newTurn_displaysNoCapturedPieces()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertEquals(
                    "TAKEN Alice / nothing",
                    text(fixture.view, "white-captures"));
            assertEquals(
                    "TAKEN Bob / nothing",
                    text(fixture.view, "black-captures"));
        });
    }

    @Test
    public void refresh_afterWhiteCaptures_displaysBlackPawn()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            playWhiteCapture(fixture.turn);

            fixture.view.refresh();

            assertEquals(
                    "TAKEN Alice / black-pawn",
                    text(fixture.view, "white-captures"));
            assertEquals(
                    "TAKEN Bob / nothing",
                    text(fixture.view, "black-captures"));
        });
    }

    @Test
    public void refresh_afterBlackRecaptures_displaysBothPawns()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            playBlackRecapture(fixture.turn);

            fixture.view.refresh();

            assertEquals(
                    "TAKEN Alice / black-pawn",
                    text(fixture.view, "white-captures"));
            assertEquals(
                    "TAKEN Bob / white-pawn",
                    text(fixture.view, "black-captures"));
        });
    }

    @Test
    public void constructor_gameInProgress_displaysPlayingStatus()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertEquals(
                    "PLAYING",
                    text(fixture.view, "game-status"));
        });
    }

    @Test
    public void refresh_whenCheckStartsAndEnds_recalculatesStatus()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            fixture.game.getBoard().movePiece(
                    WHITE_PAWN, WHITE_PAWN_TARGET);
            fixture.game.getBoard().movePiece(
                    BLACK_ROOK, CHECKING_ROOK);

            fixture.view.refresh();

            assertEquals(
                    "CHECK",
                    text(fixture.view, "game-status"));

            fixture.game.getBoard().movePiece(
                    CHECKING_ROOK, BLACK_ROOK);
            fixture.view.refresh();

            assertEquals(
                    "PLAYING",
                    text(fixture.view, "game-status"));
        });
    }

    @Test
    public void constructor_gameInProgress_showsCurrentTurn() throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();

            assertTrue(component(fixture.view, JComponent.class, "current-turn").isVisible());
        });
    }

    @Test
    public void refresh_gameOver_hidesCurrentTurn() throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            fixture.turn.resign();

            fixture.view.refresh();

            assertFalse(component(fixture.view, JComponent.class, "current-turn").isVisible());
        });
    }

    @Test
    public void refresh_whiteResigns_displaysBlackWinner()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            fixture.turn.resign();

            fixture.view.refresh();

            assertEquals(
                    "WIN Bob / DARK / gave-up",
                    text(fixture.view, "game-status"));
        });
    }

    @Test
    public void refresh_blackResigns_displaysWhiteWinner()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            playWhiteMove(fixture.turn);
            fixture.turn.resign();

            fixture.view.refresh();

            assertEquals(
                    "WIN Alice / LIGHT / gave-up",
                    text(fixture.view, "game-status"));
        });
    }

    @Test
    public void refresh_drawAgreed_displaysDrawReason()
            throws Exception {
        onEdt(() -> {
            Fixture fixture = new Fixture();
            fixture.turn.agreeToDraw();

            fixture.view.refresh();

            assertEquals(
                    "DRAW agreed",
                    text(fixture.view, "game-status"));
        });
    }

    @Test
    public void constructor_nullMessages_throwsNullPointerException()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");

            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new GameStatsView(
                            null, game, newTurn(game)));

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
                    () -> new GameStatsView(
                            new TestMessages(), null, null));

            assertEquals(
                    "game must not be null",
                    exception.getMessage());
        });
    }

    @Test
    public void constructor_nullTurn_throwsNullPointerException()
            throws Exception {
        onEdt(() -> {
            Game game = new Game("Alice", "Bob");

            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new GameStatsView(
                            new TestMessages(), game, null));

            assertEquals(
                    "turn must not be null",
                    exception.getMessage());
        });
    }

    @Test
    public void constructor_englishBundle_displaysEnglishText()
            throws Exception {
        onEdt(() -> {
            ResourceBundle messages =
                    ResourceBundle.getBundle("messages", Locale.ENGLISH);
            Game game = new Game("Alice", "Bob");
            Turn turn = newTurn(game);
            GameStatsView view = new GameStatsView(messages, game, turn);
            assertText(view, "white-player", "Alice (White)");
            assertText(view, "current-turn", "Turn: Alice (White)");
            assertText(view, "white-captures", "Alice captured: none");
            assertText(view, "game-status", "Game in progress");
        });
    }

    @Test
    public void constructor_chineseBundle_displaysChineseText()
            throws Exception {
        onEdt(() -> {
            ResourceBundle messages = ResourceBundle.getBundle(
                    "messages", Locale.SIMPLIFIED_CHINESE);
            Game game = new Game("Alice", "Bob");
            Turn turn = newTurn(game);
            GameStatsView view = new GameStatsView(messages, game, turn);
            assertText(view, "white-player", "Alice（白方）");
            assertText(view, "current-turn", "当前回合：Alice（白方）");
            assertText(view, "white-captures", "Alice 已吃棋子：无");
            turn.resign();
            view.refresh();
            assertText(view, "game-status", "Bob（黑方）因认输获胜。");
        });
    }

    private static Turn newTurn(Game game) {
        LegalMoves legalMoves =
                (board, position) -> movesFrom(position);
        PieceSelection selection =
                new PieceSelection(game.getBoard(), legalMoves);
        return new Turn(game.getBoard(), selection);
    }

    private static Set<Position> movesFrom(Position position) {
        if (WHITE_PAWN.equals(position)) {
            return Set.of(WHITE_PAWN_TARGET);
        }
        if (BLACK_PAWN.equals(position)
                || WHITE_PAWN_TARGET.equals(position) || BLACK_QUEEN.equals(position)) {
            return Set.of(CAPTURE_SQUARE);
        }
        return Set.of();
    }

    private static void playBlackRecapture(Turn turn) {
        playWhiteCapture(turn);
        turn.click(BLACK_QUEEN);
        turn.click(CAPTURE_SQUARE);
    }

    private static void playWhiteCapture(Turn turn) {
        playWhiteMove(turn);
        turn.click(BLACK_PAWN);
        turn.click(CAPTURE_SQUARE);
        turn.click(WHITE_PAWN_TARGET);
        turn.click(CAPTURE_SQUARE);
    }

    private static void playWhiteMove(Turn turn) {
        turn.click(WHITE_PAWN);
        turn.click(WHITE_PAWN_TARGET);
    }

    private static String text(Container root, String name) {
        return component(root, JLabel.class, name).getText();
    }

    private static void assertText(
            Container root, String name, String expected) {
        assertEquals(expected, text(root, name));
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
        private static final Object[][] CONTENTS = {
            {"game.player", "PLAYER {0} / {1}"},
            {"game.color.white", "LIGHT"},
            {"game.color.black", "DARK"},
            {"game.currentTurn", "MOVE {0} / {1}"},
            {"game.captured", "TAKEN {0} / {1}"},
            {"game.none", "nothing"},
            {"game.material.even", "EVEN"},
            {"game.material.ahead", "AHEAD {0} / {1} / {2}"},
            {"game.piece.black.pawn", "black-pawn"},
            {"game.piece.white.pawn", "white-pawn"},
            {"game.status.playing", "PLAYING"},
            {"game.status.check", "CHECK"},
            {"game.result.win", "WIN {0} / {1} / {2}"},
            {"game.reason.resignation", "gave-up"},
            {"game.result.draw", "DRAW {0}"},
            {"game.reason.agreement", "agreed"},
            {"game.reason.stalemate", "stalemate"},
        };

        @Override
        protected Object[][] getContents() {
            return CONTENTS.clone();
        }
    }
}
