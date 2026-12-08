package ui;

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
                game -> {
                });
        content.add(
                welcome,
                BorderLayout.CENTER);
        return content;
    }
}
