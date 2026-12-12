package ui;

import domain.*;
import domain.piece.*;

import javax.swing.*;
import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public final class GameStatsView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 8;
    private static final CheckDetector CHECK_DETECTOR = new CheckDetector();

    private final transient ResourceBundle messages;
    private final transient Game game;
    private final transient Turn turn;
    private final JTextArea currentTurnLine;
    private final JTextArea whiteCapturesLine;
    private final JTextArea blackCapturesLine;
    private final JTextArea materialLine;
    private final JTextArea statusLine;

    public GameStatsView(ResourceBundle messages, Game game, Turn turn) {
        this.messages = Objects.requireNonNull(messages, "messages must not be null");
        this.game = Objects.requireNonNull(game, "game must not be null");
        this.turn = Objects.requireNonNull(turn, "turn must not be null");
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        statusLine = addLine("game-status");
        addLine("white-player").setText(playerText(game.getWhitePlayer()));
        addLine("black-player").setText(playerText(game.getBlackPlayer()));
        currentTurnLine = addLine("current-turn");
        whiteCapturesLine = addLine("white-captures");
        blackCapturesLine = addLine("black-captures");
        materialLine = addLine("material-balance");
        refresh();
    }

    public void refresh() {
        currentTurnLine.setText(currentTurnText());
        currentTurnLine.setVisible(turn.getResult().isEmpty());
        whiteCapturesLine.setText(capturedText(PieceColor.WHITE));
        blackCapturesLine.setText(capturedText(PieceColor.BLACK));
        materialLine.setText(materialText());
        statusLine.setText(statusText());
    }

    private String materialText() {
        int whiteAdvantage = turn.getMaterialAdvantage(PieceColor.WHITE);
        if (whiteAdvantage == 0) {
            return messages.getString("game.material.even");
        }
        PieceColor leader = whiteAdvantage > 0 ? PieceColor.WHITE : PieceColor.BLACK;
        Player player = playerFor(leader);
        return format("game.material.ahead", player.getName(), colorText(leader), Math.abs(whiteAdvantage));
    }

    private String statusText() {
        return turn.getResult()
                .map(this::resultText)
                .orElseGet(this::inProgressStatusText);
    }

    private String inProgressStatusText() {
        boolean inCheck = CHECK_DETECTOR.isInCheck(game.getBoard(), turn.getCurrentColor());
        String key = inCheck
                ? "game.status.check"
                : "game.status.playing";
        return messages.getString(key);
    }

    private String resultText(GameResult result) {
        String reason = reasonText(result);
        return result.getWinner()
                .map(winner -> winnerText(winner, reason))
                .orElseGet(() -> format("game.result.draw", reason));
    }

    private String winnerText(PieceColor winner, String reason) {
        Player player = playerFor(winner);
        return format("game.result.win", player.getName(), colorText(winner), reason);
    }

    private String reasonText(GameResult result) {
        String reason = result.getReason().name().toLowerCase(Locale.ROOT);
        return messages.getString("game.reason." + reason);
    }

    private String capturedText(PieceColor capturer) {
        Player player = playerFor(capturer);
        return format("game.captured", player.getName(), piecesText(turn.getCapturedBy(capturer)));
    }

    private String piecesText(List<Piece> pieces) {
        if (pieces.isEmpty()) {
            return messages.getString("game.none");
        }
        return pieces.stream()
                .map(this::pieceText)
                .collect(Collectors.joining(" "));
    }

    private String pieceText(Piece piece) {
        String color = piece.getColor().name().toLowerCase(Locale.ROOT);
        String type = piece.getType().name().toLowerCase(Locale.ROOT);
        return messages.getString("game.piece." + color + "." + type);
    }

    private JTextArea addLine(String name) {
        JTextArea line = createLine(name);
        add(line);
        add(Box.createVerticalStrut(GAP));
        return line;
    }

    private static JTextArea createLine(String name) {
        JTextArea line = new JTextArea();
        line.setName(name);
        line.setEditable(false);
        line.setFocusable(false);
        line.setOpaque(false);
        line.setLineWrap(true);
        line.setWrapStyleWord(true);
        line.setFont(UIManager.getFont("Label.font"));
        line.setBorder(BorderFactory.createEmptyBorder());
        return line;
    }

    private String playerText(Player player) {
        return format("game.player", player.getName(), colorText(player.getColor()));
    }

    private String currentTurnText() {
        Player player = playerFor(turn.getCurrentColor());
        return format("game.currentTurn", player.getName(), colorText(player.getColor()));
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

    private String format(String key, Object... arguments) {
        return MessageFormat.format(messages.getString(key), arguments);
    }
}
