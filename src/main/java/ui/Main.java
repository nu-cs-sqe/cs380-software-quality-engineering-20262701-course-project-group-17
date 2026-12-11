package ui;

import domain.Game;
import language.Languages;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.ResourceBundle;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        launch(Main::showApplication);
    }

    static void launch(Runnable action) {
        SwingUtilities.invokeLater(action);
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

    static JPanel createContent(Languages languages) {
        Objects.requireNonNull(languages, "languages must not be null");
        JPanel content = new JPanel(new BorderLayout());
        WelcomeView welcome = new WelcomeView(languages, (game, messages) -> showGame(content, messages, game));
        content.add(welcome, BorderLayout.CENTER);
        return content;
    }

    private static void showGame(
            JPanel content,
            ResourceBundle messages,
            Game game) {
        replaceContent(
                content,
                new MainView(messages, game));
        retitleWindow(content, messages);
    }

    private static void retitleWindow(JPanel content, ResourceBundle messages) {
        Window window = SwingUtilities.getWindowAncestor(content);
        if (window instanceof Frame) {
            ((Frame) window).setTitle(messages.getString("welcome.title"));
        }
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

        Window window =
                SwingUtilities.getWindowAncestor(content);
        if (window != null) {
            window.pack();
        }
    }

    private static void showApplication() {
        Languages languages = Languages.standard();
        ResourceBundle messages = languages.messagesFor(languages.getDefault());
        JFrame frame = new JFrame(
                messages.getString("welcome.title"));
        frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(
                createContent(languages));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
