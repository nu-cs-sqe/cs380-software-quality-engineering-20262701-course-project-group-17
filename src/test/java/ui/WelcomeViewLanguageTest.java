package ui;

import domain.Game;
import language.Languages;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;

import static java.util.Locale.*;
import static org.junit.jupiter.api.Assertions.*;
import static ui.SwingFinder.*;

public class WelcomeViewLanguageTest {
    @Test
    public void constructor_languages_listsEachLanguageByItsOwnName() throws Exception {
        onEdt(() -> {
            WelcomeView view = new WelcomeView(Languages.standard(), (game, messages) -> {
            });

            JComboBox<?> selector = selector(view);

            assertEquals(2, selector.getItemCount());
            assertEquals("English", shownName(selector, 0));
            assertEquals("中文", shownName(selector, 1));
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

    private static JComboBox<?> selector(WelcomeView view) {
        return component(view, JComboBox.class, "language-selector");
    }

    @SuppressWarnings("unchecked")
    private static String shownName(JComboBox<?> selector, int index) {
        JComboBox<Object> box = (JComboBox<Object>) selector;
        JLabel shown = (JLabel) box.getRenderer().getListCellRendererComponent(
                new JList<>(), box.getItemAt(index), index, false, false);
        return shown.getText();
    }
}
