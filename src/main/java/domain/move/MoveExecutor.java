package domain.move;

import domain.Board;
import domain.Move;
import domain.piece.Piece;

import java.util.Optional;

public final class MoveExecutor {
    private MoveExecutor() {
    }

    public static Optional<Piece> execute(Board board, Move move) {
        board.movePiece(move.getFrom(), move.getTo());
        return Optional.empty();
    }
}
