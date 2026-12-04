package ui;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class WelcomeViewTest {

    @Test
    public void constructor_messages_displaysLocalizedTitle() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(new TestMessages(), game -> {
            });

            JLabel title = findTitle(view);

            assertEquals("Chess", title.getText());
        });
    }

    private static JLabel findTitle(WelcomeView view) {
        return Arrays.stream(view.getComponents())
                .filter(JLabel.class::isInstance)
                .map(JLabel.class::cast)
                .filter(label -> "welcome-title".equals(label.getName()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("missing welcome title"));
    }

    private static void onEdt(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

    private static final class TestMessages extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                    {"welcome.title", "Chess"}
            };
        }
    }
}