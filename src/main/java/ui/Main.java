package ui;

import domain.Game;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.ResourceBundle;

public final class Main {
    private Main() {
    }

    static JPanel createContent(ResourceBundle messages) {
        ResourceBundle checkedMessages =
                Objects.requireNonNull(
                        messages,
                        "messages must not be null");
        JPanel content =
                new JPanel(new BorderLayout());
        WelcomeView welcome = new WelcomeView(
                checkedMessages,
                game -> showGame(
                        content,
                        checkedMessages,
                        game));
        content.add(
                welcome,
                BorderLayout.CENTER);
        return content;
    }

    private static void showGame(
            JPanel content,
            ResourceBundle messages,
            Game game) {
        replaceContent(
                content,
                new MainView(messages, game));
    }

    private static void replaceContent(
            JPanel content,
            JComponent view) {
        content.removeAll();
        content.add(
                view,
                BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}
