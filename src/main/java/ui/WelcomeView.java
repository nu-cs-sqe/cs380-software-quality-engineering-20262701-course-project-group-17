package ui;

import domain.Game;
import language.Languages;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class WelcomeView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int NAME_FIELD_COLUMNS = 20;
    private static final int GAP = 12;
    private static final int BORDER = 32;
    private static final float TITLE_FONT_SIZE = 28.0F;

    private final JTextField playerOneNameField;
    private final JTextField playerTwoNameField;
    private final JLabel errorLabel;

    public WelcomeView(ResourceBundle messages, Consumer<Game> onGameStarted) {
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(onGameStarted, "game started callback must not be null");
        playerOneNameField = createNameField("player-one-name");
        playerTwoNameField = createNameField("player-two-name");
        errorLabel = createErrorLabel();
        configurePanel(messages, onGameStarted);
    }

    public WelcomeView(Languages languages, BiConsumer<Game, ResourceBundle> onGameStarted) {
        this(languages.messagesFor(languages.getDefault()), game -> onGameStarted.accept(game, null));
        ResourceBundle messages = languages.messagesFor(languages.getDefault());
        add(createLanguageRow(languages, messages), BorderLayout.SOUTH);
    }

    private static JPanel createLanguageRow(Languages languages, ResourceBundle messages) {
        JComboBox<Locale> selector = new JComboBox<>(languages.getSupported().toArray(new Locale[0]));
        selector.setName("language-selector");
        selector.setRenderer(languageNameRenderer(languages));
        selector.setSelectedItem(languages.getDefault());
        JLabel label = new JLabel(messages.getString("language.label"));
        label.setName("language-label");
        label.setLabelFor(selector);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        row.add(label);
        row.add(selector);
        return row;
    }

    private static ListCellRenderer<Object> languageNameRenderer(Languages languages) {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        return (list, locale, index, selected, focused) -> renderer.getListCellRendererComponent(
                list, languages.displayName((Locale) locale), index, selected, focused);
    }

    private void configurePanel(ResourceBundle messages, Consumer<Game> onGameStarted) {
        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(BORDER, BORDER, BORDER, BORDER));
        add(createTitle(messages), BorderLayout.NORTH);
        add(createForm(messages, onGameStarted), BorderLayout.CENTER);
    }

    private JLabel createTitle(ResourceBundle messages) {
        JLabel title = new JLabel(messages.getString("welcome.title"), SwingConstants.CENTER);
        title.setName("welcome-title");
        title.setFont(title.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        return title;
    }

    private JPanel createForm(ResourceBundle messages, Consumer<Game> onGameStarted) {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(createNameRow(messages.getString("welcome.playerOne"), playerOneNameField));
        form.add(Box.createVerticalStrut(GAP));
        form.add(createNameRow(messages.getString("welcome.playerTwo"), playerTwoNameField));
        form.add(Box.createVerticalStrut(GAP));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(GAP));
        form.add(createStartButton(messages, onGameStarted));
        return form;
    }

    private JPanel createNameRow(String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        row.add(label);
        row.add(field);
        return row;
    }

    private JTextField createNameField(String componentName) {
        JTextField field = new JTextField(NAME_FIELD_COLUMNS);
        field.setName(componentName);
        return field;
    }

    private JLabel createErrorLabel() {
        JLabel error = new JLabel("");
        error.setName("validation-message");
        error.setForeground(Color.RED);
        error.setAlignmentX(Component.CENTER_ALIGNMENT);
        error.setVisible(false);
        return error;
    }

    private JButton createStartButton(ResourceBundle messages, Consumer<Game> onGameStarted) {
        JButton button = new JButton(messages.getString("welcome.start"));
        String invalidNameMessage = messages.getString("welcome.error.invalidName");
        button.setName("start-game");
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.addActionListener(event -> startGame(onGameStarted, invalidNameMessage));
        return button;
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

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        revalidate();
        repaint();
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        revalidate();
        repaint();
    }
}

