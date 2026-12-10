package ui;

import org.junit.jupiter.api.Test;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class SwingGameDialogsTest {
    @Test
    public void confirmResignation_englishBundle_passesLocalizedPromptAndConfirmsYes() {
        RecordingAsker asker = new RecordingAsker(JOptionPane.YES_OPTION);
        SwingGameDialogs dialogs = new SwingGameDialogs(
                ResourceBundle.getBundle("messages", Locale.ENGLISH), asker);

        boolean confirmed = dialogs.confirmResignation(null);
        SwingGameDialogs.ConfirmationPrompt prompt =
                Objects.requireNonNull(asker.prompt);

        assertAll(
                () -> assertTrue(confirmed),
                () -> assertEquals("Confirm Resignation", prompt.title()),
                () -> assertEquals("Are you sure you want to resign?", prompt.message()),
                () -> assertArrayEquals(new String[] {"Yes", "No"}, prompt.options()));
    }

    @Test
    public void acceptDraw_chineseBundle_passesLocalizedPromptAndDeclinesNo() {
        RecordingAsker asker = new RecordingAsker(JOptionPane.NO_OPTION);
        SwingGameDialogs dialogs = new SwingGameDialogs(
                ResourceBundle.getBundle("messages", Locale.SIMPLIFIED_CHINESE), asker);

        boolean accepted = dialogs.acceptDraw(null);
        SwingGameDialogs.ConfirmationPrompt prompt =
                Objects.requireNonNull(asker.prompt);

        assertAll(
                () -> assertFalse(accepted),
                () -> assertEquals("确认和棋", prompt.title()),
                () -> assertEquals("接受协议和棋吗？", prompt.message()),
                () -> assertArrayEquals(new String[] {"是", "否"}, prompt.options()));
    }

    @Test
    public void confirmResignation_dialogClosed_returnsFalse() {
        SwingGameDialogs dialogs = new SwingGameDialogs(
                ResourceBundle.getBundle("messages", Locale.ENGLISH),
                new RecordingAsker(JOptionPane.CLOSED_OPTION));

        assertFalse(dialogs.confirmResignation(null));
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
