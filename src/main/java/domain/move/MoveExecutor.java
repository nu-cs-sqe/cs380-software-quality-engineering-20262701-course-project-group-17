package domain.move;

import domain.Board;
import domain.Move;
import domain.piece.Piece;

import java.util.Objects;
import java.util.Optional;

public final class MoveExecutor {
    private MoveExecutor() {
    }

    public static Optional<Piece> execute(Board board, Move move) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(move, "move must not be null");
        if (CastlingMoves.executeIfCastling(board, move)) {
            return Optional.empty();
        }
        boolean enPassant = isEnPassant(board, move);
        Optional<Piece> captured = board.movePiece(move.getFrom(), move.getTo());
        if (enPassant) {
            return board.removePiece(EnPassant.capturedPawn(move));
        }
        return captured;
    }

    private static boolean isEnPassant(Board board, Move move) {
        return board.getLastMove()
                .flatMap(lastMove -> EnPassant.destination(board, move.getFrom(), lastMove))
                .filter(move.getTo()::equals)
                .isPresent();
    }
}
