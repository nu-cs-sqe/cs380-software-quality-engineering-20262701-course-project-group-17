package ui;

import domain.Game;

import javax.swing.*;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public final class WelcomeView extends JPanel {
    private static final long serialVersionUID = 1L;

    public WelcomeView(ResourceBundle messages, Consumer<Game> onGameStarted) {
        JLabel title = new JLabel(messages.getString("welcome.title"));
        title.setName("welcome-title");
        add(title);
        addPlayerOneInput(messages);
        addPlayerTwoInput(messages);
        addStartButton(messages);
        addValidationMessage();
    }

    private void addPlayerOneInput(ResourceBundle messages) {
        JTextField field = new JTextField();
        field.setName("player-one-name");
        JLabel label = new JLabel(messages.getString("welcome.playerOne"));
        label.setLabelFor(field);
        add(label);
        add(field);
    }

    private void addPlayerTwoInput(ResourceBundle messages) {
        JTextField field = new JTextField();
        field.setName("player-two-name");
        JLabel label = new JLabel(messages.getString("welcome.playerTwo"));
        label.setLabelFor(field);
        add(label);
        add(field);
    }

    private void addStartButton(ResourceBundle messages) {
        JButton button = new JButton(messages.getString("welcome.start"));
        button.setName("start-game");
        add(button);
    }

    private void addValidationMessage() {
        JLabel error = new JLabel("");
        error.setName("validation-message");
        error.setVisible(false);
        add(error);
    }
}