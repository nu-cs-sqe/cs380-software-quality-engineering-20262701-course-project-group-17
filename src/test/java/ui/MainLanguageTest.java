package ui;

import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.GraphicsEnvironment;

import static java.util.Locale.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static ui.SwingFinder.*;

public class MainLanguageTest {
    @Test
    public void createContent_languages_showsLanguageSelectorOnWelcomeScreen() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            assertEquals(ENGLISH, component(content, JComboBox.class, "language-selector").getSelectedItem());
        });
    }

    @Test
    public void createContent_defaultLanguage_gameScreenIsInEnglish() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            enterNamesAndStart(content);

            assertEquals("Game in progress", component(content, JTextArea.class, "game-status").getText());
            assertEquals("Resign", component(content, JButton.class, "resign-game").getText());
        });
    }

    @Test
    public void createContent_chineseChosen_gameScreenIsInChinese() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            component(content, JComboBox.class, "language-selector").setSelectedItem(CHINESE);
            enterNamesAndStart(content);

            assertEquals("游戏进行中", component(content, JTextArea.class, "game-status").getText());
            assertEquals("认输", component(content, JButton.class, "resign-game").getText());
        });
    }

    @Test
    public void createContent_nullLanguages_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> Main.createContent((Languages) null));

            assertEquals("languages must not be null", exception.getMessage());
        });
    }

    @Test
    public void createContent_chineseChosenInWindow_retitlesWindowInChinese() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "needs a display to create a window");
        onEdt(() -> {
            JFrame frame = new JFrame("Chess");
            try {
                frame.setContentPane(Main.createContent(Languages.standard()));
                component(frame.getContentPane(), JComboBox.class, "language-selector").setSelectedItem(CHINESE);
                enterNamesAndStart((JPanel) frame.getContentPane());

                assertEquals("国际象棋", frame.getTitle());
            } finally {
                frame.dispose();
            }
        });
    }

    private static void enterNamesAndStart(JPanel content) {
        component(content, JTextField.class, "player-one-name").setText("Alice");
        component(content, JTextField.class, "player-two-name").setText("Bob");
        component(content, JButton.class, "start-game").doClick(0);
    }
}
