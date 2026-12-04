package ui;

import domain.Game;

import javax.swing.*;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.Objects;

public final class WelcomeView extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField playerOneNameField;
    private final JTextField playerTwoNameField;
    private final JLabel errorLabel;

    public WelcomeView(ResourceBundle messages, Consumer<Game> onGameStarted) {
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(onGameStarted, "game started callback must not be null");
        playerOneNameField = createNameField("player-one-name");
        playerTwoNameField = createNameField("player-two-name");
        errorLabel = createErrorLabel();

        addTitle(messages);
        addNameInput(messages.getString("welcome.playerOne"), playerOneNameField);
        addNameInput(messages.getString("welcome.playerTwo"), playerTwoNameField);
        add(errorLabel);
        addStartButton(messages, onGameStarted);
    }

    private void addTitle(ResourceBundle messages) {
        JLabel title = new JLabel(messages.getString("welcome.title"));
        title.setName("welcome-title");
        add(title);
    }

    private JTextField createNameField(String componentName) {
        JTextField field = new JTextField();
        field.setName(componentName);
        return field;
    }

    private JLabel createErrorLabel() {
        JLabel error = new JLabel("");
        error.setName("validation-message");
        error.setVisible(false);
        return error;
    }

    private void addNameInput(String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        add(label);
        add(field);
    }

    private void addStartButton(ResourceBundle messages, Consumer<Game> onGameStarted) {
        JButton button = new JButton(messages.getString("welcome.start"));
        String invalidNameMessage = messages.getString("welcome.error.invalidName");
        button.setName("start-game");
        button.addActionListener(event -> startGame(onGameStarted, invalidNameMessage));
        add(button);
    }

    private void startGame(Consumer<Game> onGameStarted, String invalidNameMessage) {
        try {
            Game game = new Game(playerOneNameField.getText(), playerTwoNameField.getText());
            clearError();
            onGameStarted.accept(game);
        } catch (IllegalArgumentException ignored) {
            showError(invalidNameMessage);
        }
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }


}