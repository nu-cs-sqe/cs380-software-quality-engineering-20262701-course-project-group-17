package ui;

import domain.Game;
import domain.PieceSelection;
import domain.Turn;
import domain.move.PieceMoves;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.ResourceBundle;

public final class MainView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 12;

    public MainView(ResourceBundle messages, Game game) {
        ResourceBundle checkedMessages =
                Objects.requireNonNull(
                        messages,
                        "messages must not be null");
        Game checkedGame = Objects.requireNonNull(
                game, "game must not be null");
        Turn turn = createTurn(checkedGame);

        setLayout(new BorderLayout(GAP, GAP));
        add(
                new BoardView(checkedGame.getBoard()),
                BorderLayout.CENTER);
        add(
                new GameStatsView(
                        checkedMessages,
                        checkedGame,
                        turn),
                BorderLayout.EAST);
    }

    private static Turn createTurn(Game game) {
        PieceMoves moves = new PieceMoves();
        PieceSelection selection =
                new PieceSelection(
                        game.getBoard(),
                        moves::from);
        return new Turn(
                game.getBoard(),
                selection);
    }
}
