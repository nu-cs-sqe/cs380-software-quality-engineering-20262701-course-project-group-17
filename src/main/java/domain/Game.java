package domain;

import domain.piece.PieceColor;

public final class Game {
    private final Board board;
    private final Player whitePlayer;
    private final Player blackPlayer;

    public Game(String whitePlayerName, String blackPlayerName) {
        whitePlayer = new Player(whitePlayerName, PieceColor.WHITE);
        blackPlayer = new Player(blackPlayerName, PieceColor.BLACK);
        board = Board.createStandard();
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
}
