package ui;

import domain.Game;
import domain.Player;
import domain.Turn;
import domain.piece.PieceColor;

import javax.swing.*;
import java.awt.*;
import java.text.MessageFormat;
import java.util.ResourceBundle;

public final class GameStatsView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;

    private final transient ResourceBundle messages;
    private final transient Game game;
    private final transient Turn turn;
    private final JLabel currentTurnLabel;

    public GameStatsView(ResourceBundle messages, Game game, Turn turn) {
        this.messages = messages;
        this.game = game;
        this.turn = turn;
        setLayout(new GridLayout(0, 1, GAP, GAP));
        add(createLabel(
                "white-player",
                playerText(game.getWhitePlayer())));
        add(createLabel(
                "black-player",
                playerText(game.getBlackPlayer())));
        currentTurnLabel = addLabel("current-turn");
        refresh();
    }

    public void refresh() {
        currentTurnLabel.setText(currentTurnText());
    }

    private JLabel addLabel(String name) {
        JLabel label = createLabel(name, "");
        add(label);
        return label;
    }

    private static JLabel createLabel(
            String name, String text) {
        JLabel label = new JLabel(text);
        label.setName(name);
        return label;
    }

    private String playerText(Player player) {
        return format(
                "game.player",
                player.getName(),
                colorText(player.getColor()));
    }

    private String currentTurnText() {
        Player player = playerFor(turn.getCurrentColor());
        return format(
                "game.currentTurn",
                player.getName(),
                colorText(player.getColor()));
    }

    private Player playerFor(PieceColor color) {
        return color == PieceColor.WHITE
                ? game.getWhitePlayer()
                : game.getBlackPlayer();
    }

    private String colorText(PieceColor color) {
        String key = color == PieceColor.WHITE
                ? "game.color.white"
                : "game.color.black";
        return messages.getString(key);
    }

    private String format(
            String key, Object... arguments) {
        return MessageFormat.format(
                messages.getString(key), arguments);
    }
}