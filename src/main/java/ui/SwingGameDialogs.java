package ui;

import domain.PromotionChooser;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.Objects;
import java.util.ResourceBundle;

final class SwingGameDialogs implements GameDialogs {
    private final ResourceBundle messages;
    private final ConfirmationAsker asker;

    SwingGameDialogs(ResourceBundle messages) {
        this(messages, SwingGameDialogs::showConfirmation);
    }

    SwingGameDialogs(ResourceBundle messages, ConfirmationAsker asker) {
        this.messages = Objects.requireNonNull(
                messages, "messages must not be null");
        this.asker = Objects.requireNonNull(
                asker, "asker must not be null");
    }

    @Override
    public boolean confirmResignation(Component parent) {
        return confirm(parent, "game.dialog.resign");
    }

    @Override
    public boolean acceptDraw(Component parent) {
        return confirm(parent, "game.dialog.draw");
    }

    @Override
    public PromotionChooser promotionChooser(Component parent) {
        return new PromotionDialog(parent, messages);
    }

    private boolean confirm(Component parent, String keyPrefix) {
        int choice = asker.ask(
                parent,
                new ConfirmationPrompt(messages, keyPrefix));
        return choice == JOptionPane.YES_OPTION;
    }

    private static int showConfirmation(
            Component parent, ConfirmationPrompt prompt) {
        String[] options = prompt.options();
        return JOptionPane.showOptionDialog(
                parent, prompt.message(), prompt.title(),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
    }

    interface ConfirmationAsker {
        int ask(Component parent, ConfirmationPrompt prompt);
    }

    static final class ConfirmationPrompt {
        private final ResourceBundle messages;
        private final String keyPrefix;

        private ConfirmationPrompt(
                ResourceBundle messages, String keyPrefix) {
            this.messages = messages;
            this.keyPrefix = keyPrefix;
        }

        String title() {
            return messages.getString(keyPrefix + ".title");
        }

        String message() {
            return messages.getString(keyPrefix + ".message");
        }

        String[] options() {
            return new String[] {
                messages.getString("game.dialog.option.yes"),
                messages.getString("game.dialog.option.no")
            };
        }
    }
}
