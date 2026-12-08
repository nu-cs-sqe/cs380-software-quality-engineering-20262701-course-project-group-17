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

    public GameStatsView(ResourceBundle messages, Game game, Turn turn) {
        setLayout(new GridLayout(0, 1));
        add(createLabel(
                "white-player",
                playerText(messages, game.getWhitePlayer())));
        add(createLabel(
                "black-player",
                playerText(messages, game.getBlackPlayer())));

        Player currentPlayer =
                playerFor(game, turn.getCurrentColor());
        add(createLabel(
                "current-turn",
                format(
                        messages,
                        "game.currentTurn",
                        currentPlayer.getName(),
                        colorText(messages, currentPlayer.getColor()))));
    }

    private static Player playerFor(Game game, PieceColor color) {
        return color == PieceColor.WHITE
                ? game.getWhitePlayer()
                : game.getBlackPlayer();
    }

    private static JLabel createLabel(String name, String text) {
        JLabel label = new JLabel(text);
        label.setName(name);
        return label;
    }

    private static String playerText(
            ResourceBundle messages, Player player) {
        return format(
                messages,
                "game.player",
                player.getName(),
                colorText(messages, player.getColor()));
    }

    private static String colorText(
            ResourceBundle messages, PieceColor color) {
        String key = color == PieceColor.WHITE
                ? "game.color.white"
                : "game.color.black";
        return messages.getString(key);
    }

    private static String format(
            ResourceBundle messages,
            String key,
            Object... arguments) {
        return MessageFormat.format(
                messages.getString(key), arguments);
    }
}