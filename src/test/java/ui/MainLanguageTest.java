package ui;

import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;

import static java.util.Locale.*;
import static org.junit.jupiter.api.Assertions.*;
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

            assertEquals("Game in progress", component(content, JLabel.class, "game-status").getText());
            assertEquals("Resign", component(content, JButton.class, "resign-game").getText());
        });
    }

    @Test
    public void createContent_chineseChosen_gameScreenIsInChinese() throws Exception {
        onEdt(() -> {
            JPanel content = Main.createContent(Languages.standard());

            component(content, JComboBox.class, "language-selector").setSelectedItem(CHINESE);
            enterNamesAndStart(content);

            assertEquals("游戏进行中", component(content, JLabel.class, "game-status").getText());
            assertEquals("认输", component(content, JButton.class, "resign-game").getText());
        });
    }

    private static void enterNamesAndStart(JPanel content) {
        component(content, JTextField.class, "player-one-name").setText("Alice");
        component(content, JTextField.class, "player-two-name").setText("Bob");
        component(content, JButton.class, "start-game").doClick(0);
    }
}
