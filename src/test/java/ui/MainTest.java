package ui;

import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class MainTest {
    @Test
    public void createContent_validNames_displaysGameScreen() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            enterNamesAndStart(content, "Alice", "Bob");

            assertEquals("Alice (White)", component(content, JLabel.class, "white-player").getText());
            assertEquals("♜", component(content, JButton.class, "square-0-0").getText());
            assertFalse(isShowing(content, WelcomeView.class));
        });
    }

    @Test
    public void createContent_invalidNames_keepsWelcomeScreen() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            enterNamesAndStart(content, "   ", "Bob");

            assertTrue(isShowing(content, WelcomeView.class));
            assertFalse(isShowing(content, MainView.class));
            assertTrue(component(content, JLabel.class, "validation-message").isVisible());
        });
    }

    @Test
    public void launch_action_runsOnEventDispatchThread() throws Exception {
        AtomicBoolean ranOnEdt = new AtomicBoolean();

        Main.launch(() -> ranOnEdt.set(SwingUtilities.isEventDispatchThread()));

        SwingUtilities.invokeAndWait(() -> assertTrue(ranOnEdt.get()));
    }

    private static void enterNamesAndStart(JPanel content, String playerOne, String playerTwo) {
        component(content, JTextField.class, "player-one-name").setText(playerOne);
        component(content, JTextField.class, "player-two-name").setText(playerTwo);
        component(content, JButton.class, "start-game").doClick(0);
    }

    private static boolean isShowing(JPanel content, Class<?> type) {
        return content.getComponentCount() > 0 && type.isInstance(content.getComponent(0));
    }
}
