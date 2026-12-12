package ui;

import domain.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.function.Consumer;

public final class MainView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int GAP = 12;
    private static final int SIDEBAR_WIDTH = 240;
    private final transient PieceSelection selection;
    private final transient Turn turn;
    private final transient BoardController controller;
    private final transient GameDialogs dialogs;
    private final transient Game game;
    private final BoardView boardView;
    private final GameStatsView gameStatsView;
    private final JButton resignButton;
    private final JButton drawButton;
    private final JButton newGameButton;

    public MainView(ResourceBundle messages, Game game) {
        this(messages, game, new SwingGameDialogs(messages));
    }

    MainView(ResourceBundle messages, Game game, GameDialogs dialogs) {
        ResourceBundle checkedMessages = Objects.requireNonNull(messages, "messages must not be null");
        Game checkedGame = Objects.requireNonNull(game, "game must not be null");
        this.game = checkedGame;
        this.dialogs = Objects.requireNonNull(dialogs, "dialogs must not be null");
        selection = new PieceSelection(checkedGame.getBoard());
        turn = new Turn(checkedGame.getBoard(), selection, this.dialogs.promotionChooser(this));
        controller = new BoardController(turn);
        boardView = new BoardView(checkedGame.getBoard(), this::clickSquare);
        boardView.setName("board");
        gameStatsView = new GameStatsView(checkedMessages, checkedGame, turn);
        resignButton = createButton(checkedMessages, "game.action.resign", "resign-game");
        drawButton = createButton(checkedMessages, "game.action.offerDraw", "offer-draw");
        newGameButton = createButton(checkedMessages, "game.action.newGame", "new-game");
        configureActions();
        configurePanel();
    }

    private void configureActions() {
        resignButton.addActionListener(event -> requestResignation());
        drawButton.addActionListener(event -> requestDraw());
    }

    private void configurePanel() {
        setLayout(new BorderLayout(GAP, GAP));
        setBorder(BorderFactory.createEmptyBorder(GAP, GAP, GAP, GAP));
        add(createBoardHolder(), BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);
    }

    private JPanel createBoardHolder() {
        JPanel holder = new JPanel(new SquareLayout());
        holder.add(boardView);
        return holder;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(GAP, GAP));
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        JPanel controls = new JPanel(new GridLayout(0, 1, GAP, GAP));
        controls.add(resignButton);
        controls.add(drawButton);
        controls.add(newGameButton);
        sidebar.add(gameStatsView, BorderLayout.NORTH);
        sidebar.add(controls, BorderLayout.SOUTH);
        return sidebar;
    }

    public void addNewGameListener(Consumer<Game> listener) {
        Objects.requireNonNull(listener, "new game listener must not be null");
        newGameButton.addActionListener(event -> listener.accept(gameWithSamePlayers()));
    }

    private Game gameWithSamePlayers() {
        return new Game(game.getWhitePlayer().getName(), game.getBlackPlayer().getName());
    }

    private static JButton createButton(ResourceBundle messages, String key, String name) {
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
        refreshGameState();
    }

    private void refreshGameState() {
        boolean active = turn.getResult().isEmpty();
        resignButton.setEnabled(active);
        drawButton.setEnabled(active);
        boardView.refresh(selection.getHighlights(), selection.getSelected());
        gameStatsView.refresh();
    }
}
