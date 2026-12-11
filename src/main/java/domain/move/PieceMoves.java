package domain.move;

import domain.*;
import domain.piece.*;

import java.util.*;

public final class PieceMoves {
    private final Map<PieceType, MoveRule> rules = new EnumMap<>(PieceType.class);

    public PieceMoves() {
        rules.put(PieceType.KING, JumpRule.king());
        rules.put(PieceType.QUEEN, SlideRule.queen());
        rules.put(PieceType.ROOK, SlideRule.rook());
        rules.put(PieceType.BISHOP, SlideRule.bishop());
        rules.put(PieceType.KNIGHT, JumpRule.knight());
        rules.put(PieceType.PAWN, new PawnRule());
    }

    public Set<Position> from(Board board, Position position) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(position, "position must not be null");
        Piece piece = pieceAt(board, position);
        Set<Position> destinations = new HashSet<>(
                rules.get(piece.getType()).destinations(board, position, piece.getColor()));
        enPassantDestination(board, position).ifPresent(destinations::add);
        return Set.copyOf(destinations);
    }

    private static Piece pieceAt(Board board, Position position) {
        return board.getPiece(position)
                .orElseThrow(() -> new IllegalArgumentException("position must hold a piece"));
    }

    private static Optional<Position> enPassantDestination(Board board, Position from) {
        return board.getLastMove().flatMap(lastMove -> EnPassant.destination(board, from, lastMove));
    }
}
