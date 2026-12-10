package domain;

import domain.piece.PieceColor;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class SafeMoves implements LegalMoves {
    private final LegalMoves candidates;
    private final CheckDetector checkDetector = new CheckDetector();

    public SafeMoves(LegalMoves candidates) {
        this.candidates = Objects.requireNonNull(candidates, "candidates must not be null");
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(position, "position must not be null");
        PieceColor mover = colorAt(board, position);
        return candidates.from(board, position).stream()
                .filter(destination -> keepsKingSafe(board, new Move(position, destination), mover))
                .collect(Collectors.toSet());
    }

    private static PieceColor colorAt(Board board, Position position) {
        return board.getPiece(position)
                .orElseThrow(() -> new IllegalArgumentException("position must hold a piece"))
                .getColor();
    }

    private boolean keepsKingSafe(Board board, Move move, PieceColor mover) {
        Board after = board.copy();
        after.movePiece(move.getFrom(), move.getTo());
        return !checkDetector.isInCheck(after, mover);
    }
}
