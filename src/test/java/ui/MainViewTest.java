package ui;

import domain.Game;
import org.junit.jupiter.api.Test;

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



    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class TestMessages
            extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[0][0];
        }
    }
}
