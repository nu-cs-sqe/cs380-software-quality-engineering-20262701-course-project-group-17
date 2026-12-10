package ui;

import domain.Game;
import domain.PieceSelection;
import domain.Position;
import domain.PromotionChooser;
import domain.SafeMoves;
import domain.Turn;
import domain.move.PieceMoves;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.ResourceBundle;

public final class MainView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 12;
    private final transient Turn turn;
    private final transient BoardController controller;
    private final transient GameDialogs dialogs;
    private final BoardView boardView;
    private final GameStatsView gameStatsView;
    private final JButton resignButton;
    private final JButton drawButton;

    public MainView(ResourceBundle messages, Game game) {
        this(messages, game, new SwingGameDialogs(messages));
    }

    MainView(
            ResourceBundle messages, Game game,
            GameDialogs dialogs) {
        ResourceBundle checkedMessages = Objects.requireNonNull(
                messages, "messages must not be null");
        Game checkedGame = Objects.requireNonNull(
                game, "game must not be null");
        this.dialogs = Objects.requireNonNull(
                dialogs, "dialogs must not be null");
        turn = createTurn(checkedGame, this.dialogs.promotionChooser(this));
        controller = new BoardController(turn);
        boardView = new BoardView(checkedGame.getBoard(), this::clickSquare);
        gameStatsView = new GameStatsView(
                checkedMessages, checkedGame, turn);
        resignButton = createButton(
                checkedMessages, "game.action.resign", "resign-game");
        drawButton = createButton(
                checkedMessages, "game.action.offerDraw", "offer-draw");
        configureActions();
        configurePanel();
    }

    private void configureActions() {
        resignButton.addActionListener(
                event -> requestResignation());
        drawButton.addActionListener(
                event -> requestDraw());
    }

    private void configurePanel() {
        setLayout(new BorderLayout(GAP, GAP));
        add(boardView, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(GAP, GAP));
        JPanel controls = new JPanel(new GridLayout(0, 1, GAP, GAP));
        controls.add(resignButton);
        controls.add(drawButton);
        sidebar.add(gameStatsView, BorderLayout.CENTER);
        sidebar.add(controls, BorderLayout.SOUTH);
        return sidebar;
    }

    private static JButton createButton(
            ResourceBundle messages, String key, String name) {
        JButton button = new JButton(messages.getString(key));
        button.setName(name);
        return button;
    }

    private void requestResignation() {
        if (dialogs.confirmResignation(this)) {
            finishGame(turn::resign);
        }
    }

    private void requestDraw() {
        if (dialogs.acceptDraw(this)) {
            finishGame(turn::agreeToDraw);
        }
    }

    private void finishGame(Runnable endGame) {
        endGame.run();
        refreshGameState();
    }

    private void clickSquare(Position position) {
        controller.click(position);
        boardView.refresh();
        refreshGameState();
    }

    private void refreshGameState() {
        boolean active = turn.getResult().isEmpty();
        resignButton.setEnabled(active);
        drawButton.setEnabled(active);
        gameStatsView.refresh();
    }

    private static Turn createTurn(Game game, PromotionChooser promotionChooser) {
        PieceSelection selection =
                new PieceSelection(
                        game.getBoard(),
                        new SafeMoves(new PieceMoves()::from));
        return new Turn(
                game.getBoard(),
                selection,
                promotionChooser);
    }
}
