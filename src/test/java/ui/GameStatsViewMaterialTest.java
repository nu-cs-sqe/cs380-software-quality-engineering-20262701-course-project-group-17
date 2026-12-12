package ui;

import domain.*;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class GameStatsViewMaterialTest {
    private static final ResourceBundle ENGLISH = ResourceBundle.getBundle("messages", Locale.ENGLISH);
    private static final ResourceBundle CHINESE = ResourceBundle.getBundle("messages", Locale.CHINESE);

    @Test
    public void constructor_newGame_showsEvenMaterial() throws Exception {
        onEdt(() -> {
            Match match = new Match(ENGLISH);

            assertEquals("Material is even", materialText(match.view));
        });
    }

    @Test
    public void refresh_afterWhiteCapturesPawn_showsWhiteAhead() throws Exception {
        onEdt(() -> {
            Match match = new Match(ENGLISH);

            match.play(at(6, 4), at(4, 4));
            match.play(at(1, 3), at(3, 3));
            match.play(at(4, 4), at(3, 3));

            assertEquals("Alice (White) is ahead by 1", materialText(match.view));
        });
    }

    @Test
    public void refresh_afterBlackCapturesPawn_showsBlackAhead() throws Exception {
        onEdt(() -> {
            Match match = new Match(ENGLISH);

            match.play(at(6, 4), at(4, 4));
            match.play(at(1, 3), at(3, 3));
            match.play(at(6, 0), at(5, 0));
            match.play(at(3, 3), at(4, 4));

            assertEquals("Bob (Black) is ahead by 1", materialText(match.view));
        });
    }

    @Test
    public void refresh_afterEqualTrade_showsEvenMaterial() throws Exception {
        onEdt(() -> {
            Match match = new Match(ENGLISH);

            match.play(at(6, 4), at(4, 4));
            match.play(at(1, 3), at(3, 3));
            match.play(at(4, 4), at(3, 3));
            match.play(at(0, 3), at(3, 3));

            assertEquals("Material is even", materialText(match.view));
        });
    }

    @Test
    public void refresh_chineseBundle_showsChineseMaterialText() throws Exception {
        onEdt(() -> {
            Match match = new Match(CHINESE);
            assertEquals("子力均等", materialText(match.view));

            match.play(at(6, 4), at(4, 4));
            match.play(at(1, 3), at(3, 3));
            match.play(at(4, 4), at(3, 3));

            assertEquals("Alice（白方）领先 1 分", materialText(match.view));
        });
    }

    private static String materialText(GameStatsView view) {
        return component(view, JTextArea.class, "material-balance").getText();
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }

    private static final class Match {
        private final Turn turn;
        private final GameStatsView view;

        private Match(ResourceBundle messages) {
            Game game = new Game("Alice", "Bob");
            turn = new Turn(game.getBoard(), new PieceSelection(game.getBoard()));
            view = new GameStatsView(messages, game, turn);
        }

        private void play(Position from, Position to) {
            turn.click(from);
            turn.click(to);
            view.refresh();
        }
    }
}
