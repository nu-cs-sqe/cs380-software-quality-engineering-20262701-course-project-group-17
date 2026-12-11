package ui;

import domain.Game;
import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;

import static java.util.Locale.*;
import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class WelcomeViewLanguageTest {
    private static final String CHINESE_ERROR = "请输入两位玩家的姓名，每个姓名须为 1 至 30 个字符。";

    @Test
    public void constructor_languages_listsEachLanguageByItsOwnName() throws Exception {
        onEdt(() -> {
            Languages languages = Languages.standard();
            WelcomeView view = new WelcomeView(languages, (game, messages) -> {
            });

            JComboBox<?> selector = selector(view);

            List<Locale> supported = languages.getSupported();
            assertEquals(supported.size(), selector.getItemCount());
            for (int index = 0; index < supported.size(); index++) {
                assertEquals(languages.displayName(supported.get(index)), shownName(selector, index));
            }
        });
    }

    @Test
    public void constructor_languages_selectsEnglishByDefault() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            assertEquals(ENGLISH, selector(view).getSelectedItem());
            assertEquals("Language", labelFor(view, selector(view)).getText());
            assertEquals("Chess", component(view, JLabel.class, "welcome-title").getText());
        });
    }

    @Test
    public void chooseLanguage_chinese_translatesWelcomeScreenRightAway() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            selector(view).setSelectedItem(CHINESE);

            assertEquals("国际象棋", component(view, JLabel.class, "welcome-title").getText());
            assertEquals("玩家 1 姓名（白方）", fieldLabel(view, "player-one-name"));
            assertEquals("玩家 2 姓名（黑方）", fieldLabel(view, "player-two-name"));
            assertEquals("开始游戏", component(view, JButton.class, "start-game").getText());
            assertEquals("语言", labelFor(view, selector(view)).getText());
        });
    }

    @Test
    public void chooseLanguage_chineseThenEnglish_restoresEnglish() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            selector(view).setSelectedItem(CHINESE);
            selector(view).setSelectedItem(ENGLISH);

            assertEquals("Chess", component(view, JLabel.class, "welcome-title").getText());
            assertEquals("Player 1 name (White)", fieldLabel(view, "player-one-name"));
            assertEquals("Start Game", component(view, JButton.class, "start-game").getText());
            assertEquals("Language", labelFor(view, selector(view)).getText());
        });
    }

    @Test
    public void startGame_invalidNameInChinese_showsChineseError() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            selector(view).setSelectedItem(CHINESE);
            component(view, JButton.class, "start-game").doClick(0);

            assertEquals(CHINESE_ERROR, component(view, JLabel.class, "validation-message").getText());
        });
    }

    @Test
    public void chooseLanguage_whileNameErrorShows_translatesError() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            component(view, JButton.class, "start-game").doClick(0);
            selector(view).setSelectedItem(CHINESE);

            JLabel error = component(view, JLabel.class, "validation-message");
            assertTrue(error.isVisible());
            assertEquals(CHINESE_ERROR, error.getText());
        });
    }

    @Test
    public void startGame_defaultLanguage_passesGameAndEnglishMessages() throws Exception {
        onEdt(() -> {
            AtomicReference<Game> startedGame = new AtomicReference<>();
            AtomicReference<ResourceBundle> chosenMessages = new AtomicReference<>();
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
                startedGame.set(game);
                chosenMessages.set(messages);
            });

            enterNamesAndStart(view);

            assertEquals("Alice", startedGame.get().getWhitePlayer().getName());
            assertEquals("Chess", chosenMessages.get().getString("welcome.title"));
        });
    }

    @Test
    public void startGame_afterChoosingChinese_passesChineseMessages() throws Exception {
        onEdt(() -> {
            AtomicReference<ResourceBundle> chosenMessages = new AtomicReference<>();
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> chosenMessages.set(messages));

            selector(view).setSelectedItem(CHINESE);
            enterNamesAndStart(view);

            assertEquals("国际象棋", chosenMessages.get().getString("welcome.title"));
        });
    }

    @Test
    public void constructor_nullLanguages_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new WelcomeView((Languages) null, (game, messages) -> {
                    }));

            assertEquals("languages must not be null", exception.getMessage());
        });
    }

    @Test
    public void constructor_languagesWithNullCallback_throwsNullPointerException() throws Exception {
        onEdt(() -> {
            Languages languages = Languages.standard();

            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new WelcomeView(languages, (BiConsumer<Game, ResourceBundle>) null));

            assertEquals("game started callback must not be null", exception.getMessage());
        });
    }

    private static void enterNamesAndStart(WelcomeView view) {
        component(view, JTextField.class, "player-one-name").setText("Alice");
        component(view, JTextField.class, "player-two-name").setText("Bob");
        component(view, JButton.class, "start-game").doClick(0);
    }

    private static JComboBox<?> selector(WelcomeView view) {
        return component(view, JComboBox.class, "language-selector");
    }

    private static String fieldLabel(WelcomeView view, String fieldName) {
        return labelFor(view, component(view, JTextField.class, fieldName)).getText();
    }

    @SuppressWarnings("unchecked")
    private static String shownName(JComboBox<?> selector, int index) {
        JComboBox<Object> box = (JComboBox<Object>) selector;
        JLabel shown = (JLabel) box.getRenderer().getListCellRendererComponent(
                new JList<>(), box.getItemAt(index), index, false, false);
        return shown.getText();
    }
}
