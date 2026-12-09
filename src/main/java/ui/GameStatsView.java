package ui;

import domain.Game;
import domain.Player;
import domain.Turn;
import domain.piece.PieceColor;
import domain.piece.Piece;
import domain.GameResult;
import domain.CheckDetector;

import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.Objects;


public final class GameStatsView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private static final CheckDetector CHECK_DETECTOR =
            new CheckDetector();

    private final transient ResourceBundle messages;
    private final transient Game game;
    private final transient Turn turn;
    private final JLabel currentTurnLabel;
    private final JLabel whiteCapturesLabel;
    private final JLabel blackCapturesLabel;
    private final JLabel statusLabel;

    public GameStatsView(ResourceBundle messages, Game game, Turn turn) {
        this.messages = Objects.requireNonNull(
                messages, "messages must not be null");
        this.game = Objects.requireNonNull(
                game, "game must not be null");
        this.turn = Objects.requireNonNull(
                turn, "turn must not be null");
        statusLabel = addLabel("game-status");
        setLayout(new GridLayout(0, 1, GAP, GAP));
        add(createLabel(
                "white-player",
                playerText(game.getWhitePlayer())));
        add(createLabel(
                "black-player",
                playerText(game.getBlackPlayer())));
        currentTurnLabel = addLabel("current-turn");
        whiteCapturesLabel = addLabel("white-captures");
        blackCapturesLabel = addLabel("black-captures");
        refresh();
    }



    public void refresh() {
        currentTurnLabel.setText(currentTurnText());
        whiteCapturesLabel.setText(
                capturedText(PieceColor.WHITE));
        blackCapturesLabel.setText(
                capturedText(PieceColor.BLACK));
        statusLabel.setText(statusText());
    }

    private String statusText() {
        return turn.getResult()
                .map(this::resultText)
                .orElseGet(this::inProgressStatusText);
    }

    private String inProgressStatusText() {
        boolean inCheck = CHECK_DETECTOR.isInCheck(
                game.getBoard(), turn.getCurrentColor());
        String key = inCheck
                ? "game.status.check"
                : "game.status.playing";
        return messages.getString(key);
    }

    private String resultText(GameResult result) {
        String reason = reasonText(result);
        return result.getWinner()
                .map(winner ->
                        winnerText(winner, reason))
                .orElseGet(() ->
                        format("game.result.draw", reason));
    }

    private String winnerText(
            PieceColor winner, String reason) {
        Player player = playerFor(winner);
        return format(
                "game.result.win",
                player.getName(),
                colorText(winner),
                reason);
    }

    private String reasonText(GameResult result) {
        String reason = result.getReason()
                .name().toLowerCase(Locale.ROOT);
        return messages.getString(
                "game.reason." + reason);
    }

    private String capturedText(PieceColor capturer) {
        Player player = playerFor(capturer);
        List<Piece> captured = turn.getCapturedBy(capturer);
        String pieces = captured.isEmpty()
                ? messages.getString("game.none")
                : captured.stream()
                .map(this::pieceText)
                .collect(Collectors.joining(" "));
        return format(
                "game.captured", player.getName(), pieces);
    }

    private String pieceText(Piece piece) {
        String color = piece.getColor()
                .name().toLowerCase(Locale.ROOT);
        String type = piece.getType()
                .name().toLowerCase(Locale.ROOT);
        return messages.getString(
                "game.piece." + color + "." + type);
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
