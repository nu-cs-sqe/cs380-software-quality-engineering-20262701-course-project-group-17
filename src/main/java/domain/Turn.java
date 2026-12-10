package domain;

import domain.move.MoveExecutor;
import domain.move.Promotion;
import domain.piece.Piece;
import domain.piece.PieceColor;
import domain.piece.PieceType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Turn {
    private final Board board;
    private final PieceSelection selection;
    private final PromotionChooser promotionChooser;
    private final CapturedPieces capturedPieces = new CapturedPieces();
    private final CheckDetector checkDetector = new CheckDetector();
    private PieceColor currentColor = PieceColor.WHITE;
    private GameResult result;

    public Turn(Board board, PieceSelection selection) {
        this(board, selection, color -> PieceType.QUEEN);
    }

    public Turn(Board board, PieceSelection selection, PromotionChooser promotionChooser) {
        this.board = Objects.requireNonNull(board, "board must not be null");
        this.selection = Objects.requireNonNull(selection, "selection must not be null");
        this.promotionChooser = Objects.requireNonNull(promotionChooser, "promotionChooser must not be null");
    }

    public void click(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        if (isGameOver()) {
            return;
        }
        if (isHighlighted(position)) {
            moveSelectedPieceTo(position);
            passTurn();
            endIfNoLegalMove();
        } else {
            selection.select(position, currentColor);
        }
    }

    private boolean isHighlighted(Position position) {
        return selection.getHighlights().contains(position);
    }

    private void moveSelectedPieceTo(Position position) {
        Move move = new Move(selection.getSelected().orElseThrow(), position);
        MoveExecutor.execute(board, move).ifPresent(capturedPieces::add);
        promoteIfDue(position);
        selection.clear();
    }

    private void promoteIfDue(Position position) {
        if (Promotion.isDue(board, position)) {
            Promotion.promote(board, position, promotionChooser.choose(currentColor));
        }
    }

    private void passTurn() {
        currentColor = opponent();
    }

    private void endIfNoLegalMove() {
        if (selection.hasAnyLegalMove(currentColor)) {
            return;
        }
        if (checkDetector.isInCheck(board, currentColor)) {
            endGame(GameResult.win(opponent(), EndReason.CHECKMATE));
        } else {
            endGame(GameResult.draw(EndReason.STALEMATE));
        }
    }

    private PieceColor opponent() {
        return isWhiteTurn() ? PieceColor.BLACK : PieceColor.WHITE;
    }

    private boolean isWhiteTurn() {
        return currentColor == PieceColor.WHITE;
    }

    public PieceColor getCurrentColor() {
        return currentColor;
    }

    public List<Piece> getCapturedBy(PieceColor capturer) {
        return capturedPieces.getCapturedBy(capturer);
    }

    public void resign() {
        requireGameNotOver();
        endGame(GameResult.win(opponent(), EndReason.RESIGNATION));
    }

    public void agreeToDraw() {
        requireGameNotOver();
        endGame(GameResult.draw(EndReason.AGREEMENT));
    }

    private void endGame(GameResult gameResult) {
        result = gameResult;
        selection.clear();
    }

    private void requireGameNotOver() {
        if (isGameOver()) {
            throw new IllegalStateException("game is already over");
        }
    }

    private boolean isGameOver() {
        return result != null;
    }

    public Optional<GameResult> getResult() {
        return Optional.ofNullable(result);
    }
}
