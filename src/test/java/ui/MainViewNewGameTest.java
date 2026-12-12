package ui;

import domain.Game;
import domain.Position;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class MainViewNewGameTest {
    @Test
    public void constructor_englishMessages_showsNewGameButton() throws Exception {
        onEdt(() -> {
            MainView view = new MainView(messagesFor(Locale.ENGLISH), new Game("Alice", "Bob"));

            assertEquals("New Game", component(view, JButton.class, "new-game").getText());
        });
    }

    @Test
    public void constructor_chineseMessages_showsLocalizedNewGameButton() throws Exception {
        onEdt(() -> {
            MainView view = new MainView(messagesFor(Locale.CHINESE), new Game("Alice", "Bob"));

            assertEquals("新游戏", component(view, JButton.class, "new-game").getText());
        });
    }

    @Test
    public void clickNewGame_afterMove_startsFreshGameWithSamePlayers() throws Exception {
        onEdt(() -> {
            Game finished = new Game("Alice", "Bob");
            AtomicReference<Game> started = new AtomicReference<>();
            MainView view = new MainView(messagesFor(Locale.ENGLISH), finished);
            view.addNewGameListener(started::set);
            clickSquare(view, 6, 4);
            clickSquare(view, 4, 4);

            component(view, JButton.class, "new-game").doClick(0);

            Game fresh = started.get();
            assertNotSame(finished, fresh);
            assertEquals("Alice", fresh.getWhitePlayer().getName());
            assertEquals("Bob", fresh.getBlackPlayer().getName());
            assertEquals(Optional.of(new Piece(PieceType.PAWN, PieceColor.WHITE)),
                    fresh.getBoard().getPiece(new Position(6, 4)));
            assertEquals(Optional.empty(), fresh.getBoard().getPiece(new Position(4, 4)));
        });
    }

    @Test
    public void clickNewGame_noListener_keepsCurrentBoard() throws Exception {
        onEdt(() -> {
            MainView view = new MainView(messagesFor(Locale.ENGLISH), new Game("Alice", "Bob"));
            clickSquare(view, 6, 4);
            clickSquare(view, 4, 4);

            component(view, JButton.class, "new-game").doClick(0);

            assertEquals("♙", component(view, JButton.class, "square-4-4").getText());
        });
    }

    @Test
    public void addNewGameListener_null_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            MainView view = new MainView(messagesFor(Locale.ENGLISH), new Game("Alice", "Bob"));

            NullPointerException exception =
                    assertThrows(NullPointerException.class, () -> view.addNewGameListener(null));

            assertEquals("new game listener must not be null", exception.getMessage());
        });
    }

    private static ResourceBundle messagesFor(Locale locale) {
        return ResourceBundle.getBundle("messages", locale);
    }

    private static void clickSquare(MainView view, int row, int col) {
        component(view, JButton.class, "square-" + row + "-" + col).doClick(0);
    }
}
