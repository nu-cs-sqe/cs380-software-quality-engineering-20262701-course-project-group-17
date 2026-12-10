package ui;

import org.junit.jupiter.api.Test;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

public class SwingGameDialogsTest {
    @Test
    public void confirmResignation_englishBundle_passesLocalizedPromptAndConfirmsYes() {
        RecordingAsker asker = new RecordingAsker(JOptionPane.YES_OPTION);
        SwingGameDialogs dialogs = new SwingGameDialogs(
                ResourceBundle.getBundle("messages", Locale.ENGLISH), asker);

        boolean confirmed = dialogs.confirmResignation(null);

        assertAll(
                () -> assertTrue(confirmed),
                () -> assertEquals("Confirm Resignation", asker.prompt.title()),
                () -> assertEquals("Are you sure you want to resign?", asker.prompt.message()),
                () -> assertArrayEquals(new String[] {"Yes", "No"}, asker.prompt.options()));
    }

    private static final class RecordingAsker implements SwingGameDialogs.ConfirmationAsker {
        private final int answer;
        private SwingGameDialogs.ConfirmationPrompt prompt;

        private RecordingAsker(int answer) {
            this.answer = answer;
        }

        @Override
        public int ask(Component parent, SwingGameDialogs.ConfirmationPrompt shownPrompt) {
            prompt = shownPrompt;
            return answer;
        }
    }
}
