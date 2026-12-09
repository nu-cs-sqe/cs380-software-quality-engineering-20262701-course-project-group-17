package ui;

import domain.piece.*;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class PromotionDialogTest {
    @Test
    public void choose_dialogShown_offersLocalizedChoicesInOrder() {
        RecordingAsker asker = new RecordingAsker(0);
        PromotionDialog dialog = new PromotionDialog(new TestMessages(), asker);

        dialog.choose(PieceColor.WHITE);

        assertEquals("Promote pawn", asker.title);
        assertEquals("Choose a piece:", asker.prompt);
        assertEquals(List.of("Queen", "Rook", "Bishop", "Knight"), asker.options);
    }

    @Test
    public void choose_playerPicksBishop_returnsBishop() {
        PromotionDialog dialog = new PromotionDialog(new TestMessages(), new RecordingAsker(2));

        assertEquals(PieceType.BISHOP, dialog.choose(PieceColor.BLACK));
    }

    @Test
    public void choose_dialogClosedWithoutPicking_returnsQueen() {
        PromotionDialog dialog = new PromotionDialog(new TestMessages(), new RecordingAsker(JOptionPane.CLOSED_OPTION));

        assertEquals(PieceType.QUEEN, dialog.choose(PieceColor.WHITE));
    }

    @Test
    public void constructor_nullMessages_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new PromotionDialog(null, new RecordingAsker(0)));

        assertEquals("messages must not be null", exception.getMessage());
    }

    @Test
    public void choose_realBundles_haveLabelsInEnglishAndChinese() {
        RecordingAsker english = new RecordingAsker(0);
        RecordingAsker chinese = new RecordingAsker(0);

        new PromotionDialog(ResourceBundle.getBundle("messages", Locale.ENGLISH), english).choose(PieceColor.WHITE);
        new PromotionDialog(ResourceBundle.getBundle("messages", Locale.CHINESE), chinese).choose(PieceColor.WHITE);

        assertEquals(List.of("Queen", "Rook", "Bishop", "Knight"), english.options);
        assertEquals(List.of("后", "车", "象", "马"), chinese.options);
    }

    private static final class RecordingAsker implements PromotionDialog.OptionAsker {
        private final int answer;
        private String title;
        private String prompt;
        private List<String> options;

        RecordingAsker(int answer) {
            this.answer = answer;
        }

        @Override
        public int ask(String dialogTitle, String dialogPrompt, String[] choices) {
            title = dialogTitle;
            prompt = dialogPrompt;
            options = List.of(choices);
            return answer;
        }
    }

    private static final class TestMessages extends ListResourceBundle {
        @Override
        protected Object[][] getContents() {
            return new Object[][] {
                {"promotion.title", "Promote pawn"},
                {"promotion.prompt", "Choose a piece:"},
                {"promotion.queen", "Queen"},
                {"promotion.rook", "Rook"},
                {"promotion.bishop", "Bishop"},
                {"promotion.knight", "Knight"},
            };
        }
    }
}
