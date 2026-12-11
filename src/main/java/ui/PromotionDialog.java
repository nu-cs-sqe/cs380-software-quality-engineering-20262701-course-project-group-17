package ui;

import domain.PromotionChooser;
import domain.move.Promotion;
import domain.piece.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public final class PromotionDialog implements PromotionChooser {
    private static final PieceType DEFAULT_CHOICE = PieceType.QUEEN;

    private final ResourceBundle messages;
    private final OptionAsker asker;

    public PromotionDialog(Component parent, ResourceBundle messages) {
        this(messages, (title, prompt, options) -> JOptionPane.showOptionDialog(parent, prompt, title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]));
    }

    PromotionDialog(ResourceBundle messages, OptionAsker asker) {
        this.messages = Objects.requireNonNull(messages, "messages must not be null");
        this.asker = Objects.requireNonNull(asker, "asker must not be null");
    }

    @Override
    public PieceType choose(PieceColor color) {
        String[] options = Promotion.CHOICES.stream().map(this::label).toArray(String[]::new);
        int picked = asker.ask(messages.getString("promotion.title"), messages.getString("promotion.prompt"), options);
        return picked == JOptionPane.CLOSED_OPTION ? DEFAULT_CHOICE : Promotion.CHOICES.get(picked);
    }

    private String label(PieceType type) {
        return messages.getString("promotion." + type.name().toLowerCase(Locale.ROOT));
    }

    interface OptionAsker {
        int ask(String title, String prompt, String[] options);
    }
}
