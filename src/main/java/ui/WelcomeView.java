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
    private static final String INVALID_NAME_KEY = "welcome.error.invalidName";

    private final JLabel title = createTitle();
    private final JLabel playerOneLabel = new JLabel();
    private final JLabel playerTwoLabel = new JLabel();
    private final JTextField playerOneNameField = createNameField("player-one-name");
    private final JTextField playerTwoNameField = createNameField("player-two-name");
    private final JLabel errorLabel = createErrorLabel();
    private final JButton startButton = createStartButton();
    private transient ResourceBundle messages;

    public WelcomeView(ResourceBundle messages, Consumer<Game> onGameStarted) {
        this(messages, ignoringMessages(onGameStarted));
    }

    public WelcomeView(Languages languages, BiConsumer<Game, ResourceBundle> onGameStarted) {
        this(defaultMessages(languages), onGameStarted);
        add(createLanguageRow(languages), BorderLayout.SOUTH);
    }

    private WelcomeView(ResourceBundle messages, BiConsumer<Game, ResourceBundle> onGameStarted) {
        Objects.requireNonNull(messages, "messages must not be null");
        Objects.requireNonNull(onGameStarted, "game started callback must not be null");
        configurePanel(onGameStarted);
        showText(messages);
    }

    private static ResourceBundle defaultMessages(Languages languages) {
        Objects.requireNonNull(languages, "languages must not be null");
        return languages.messagesFor(languages.getDefault());
    }

    private static BiConsumer<Game, ResourceBundle> ignoringMessages(Consumer<Game> onGameStarted) {
        Objects.requireNonNull(onGameStarted, "game started callback must not be null");
        return (game, messages) -> onGameStarted.accept(game);
    }

    private void configurePanel(BiConsumer<Game, ResourceBundle> onGameStarted) {
        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(BORDER, BORDER, BORDER, BORDER));
        add(title, BorderLayout.NORTH);
        add(createForm(), BorderLayout.CENTER);
        startButton.addActionListener(event -> startGame(onGameStarted));
    }

    private void showText(ResourceBundle chosen) {
        messages = chosen;
        title.setText(chosen.getString("welcome.title"));
        playerOneLabel.setText(chosen.getString("welcome.playerOne"));
        playerTwoLabel.setText(chosen.getString("welcome.playerTwo"));
        startButton.setText(chosen.getString("welcome.start"));
        if (errorLabel.isVisible()) {
            errorLabel.setText(chosen.getString(INVALID_NAME_KEY));
        }
        revalidate();
        repaint();
    }

    private JPanel createLanguageRow(Languages languages) {
        JComboBox<Locale> selector = new JComboBox<>(languages.getSupported().toArray(new Locale[0]));
        selector.setName("language-selector");
        selector.setRenderer(languageNameRenderer(languages));
        selector.setSelectedItem(languages.getDefault());
        JLabel label = new JLabel(messages.getString("language.label"));
        label.setName("language-label");
        label.setLabelFor(selector);
        selector.addActionListener(event -> chooseLanguage(languages, selector, label));
        return createRow(label, selector);
    }

    private void chooseLanguage(Languages languages, JComboBox<Locale> selector, JLabel label) {
        showText(languages.messagesFor((Locale) selector.getSelectedItem()));
        label.setText(messages.getString("language.label"));
    }

    private static ListCellRenderer<Object> languageNameRenderer(Languages languages) {
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        return (list, locale, index, selected, focused) -> renderer.getListCellRendererComponent(
                list, languages.displayName((Locale) locale), index, selected, focused);
    }

    private static JLabel createTitle() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setName("welcome-title");
        label.setFont(label.getFont().deriveFont(Font.BOLD, TITLE_FONT_SIZE));
        return label;
    }

    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(createNameRow(playerOneLabel, playerOneNameField));
        form.add(Box.createVerticalStrut(GAP));
        form.add(createNameRow(playerTwoLabel, playerTwoNameField));
        form.add(Box.createVerticalStrut(GAP));
        form.add(errorLabel);
        form.add(Box.createVerticalStrut(GAP));
        form.add(startButton);
        return form;
    }

    private static JPanel createNameRow(JLabel label, JTextField field) {
        label.setLabelFor(field);
        return createRow(label, field);
    }

    private static JPanel createRow(JLabel label, JComponent input) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, GAP, 0));
        row.add(label);
        row.add(input);
        return row;
    }

    private static JTextField createNameField(String componentName) {
        JTextField field = new JTextField(NAME_FIELD_COLUMNS);
        field.setName(componentName);
        return field;
    }

    private static JLabel createErrorLabel() {
        JLabel error = new JLabel("");
        error.setName("validation-message");
        error.setForeground(Color.RED);
        error.setAlignmentX(Component.CENTER_ALIGNMENT);
        error.setVisible(false);
        return error;
    }

    private static JButton createStartButton() {
        JButton button = new JButton();
        button.setName("start-game");
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    private void startGame(BiConsumer<Game, ResourceBundle> onGameStarted) {
        try {
            Game game = new Game(playerOneNameField.getText(), playerTwoNameField.getText());
            clearError();
            onGameStarted.accept(game, messages);
        } catch (IllegalArgumentException ignored) {
            showError(messages.getString(INVALID_NAME_KEY));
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
