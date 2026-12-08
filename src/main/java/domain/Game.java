package domain;

import domain.piece.PieceColor;

public final class Game {
    private final Board board;
    private final Player whitePlayer;
    private final Player blackPlayer;
    private final Player currentPlayer;

    public Game(String player1Name, String player2Name) {
        whitePlayer = new Player(player1Name, PieceColor.WHITE);
        blackPlayer = new Player(player2Name, PieceColor.BLACK);
        board = Board.createStandard();
        currentPlayer = whitePlayer;
    }

    public Board getBoard() {
        return board;
    }

    public Player getWhitePlayer() {
        return whitePlayer;
    }

    public Player getBlackPlayer() {
        return blackPlayer;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }
}
