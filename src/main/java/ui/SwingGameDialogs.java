package ui;

import domain.PromotionChooser;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.util.Objects;
import java.util.ResourceBundle;

final class SwingGameDialogs implements GameDialogs {
    private final ResourceBundle messages;

    SwingGameDialogs(ResourceBundle messages) {
        this.messages = Objects.requireNonNull(
                messages, "messages must not be null");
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
        int choice = JOptionPane.showConfirmDialog(
                parent,
                messages.getString(keyPrefix + ".message"),
                messages.getString(keyPrefix + ".title"),
                JOptionPane.YES_NO_OPTION);
        return choice == JOptionPane.YES_OPTION;
    }
}
