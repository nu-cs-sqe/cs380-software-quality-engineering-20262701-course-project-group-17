package domain.move;

import domain.*;
import domain.piece.*;

import java.util.*;

public final class CastlingMoves implements LegalMoves {
    private static final Position BLACK_KING_HOME = new Position(0, 4);
    private static final Position BLACK_QUEEN_ROOK_HOME = new Position(0, 0);
    private static final Position BLACK_KING_ROOK_HOME = new Position(0, 7);
    private static final Position BLACK_QUEEN_SIDE_DESTINATION = new Position(0, 2);
    private static final Position BLACK_KING_SIDE_DESTINATION = new Position(0, 6);
    private static final Position WHITE_KING_HOME = new Position(7, 4);
    private static final Position WHITE_QUEEN_ROOK_HOME = new Position(7, 0);
    private static final Position WHITE_KING_ROOK_HOME = new Position(7, 7);
    private static final Position WHITE_QUEEN_SIDE_DESTINATION = new Position(7, 2);
    private static final Position WHITE_KING_SIDE_DESTINATION = new Position(7, 6);
    private static final Piece WHITE_KING = new Piece(PieceType.KING, PieceColor.WHITE);
    private static final Piece WHITE_ROOK = new Piece(PieceType.ROOK, PieceColor.WHITE);
    private static final Piece BLACK_KING = new Piece(PieceType.KING, PieceColor.BLACK);
    private static final Piece BLACK_ROOK = new Piece(PieceType.ROOK, PieceColor.BLACK);

    private final LegalMoves candidates;

    public CastlingMoves(LegalMoves candidates) {
        this.candidates = Objects.requireNonNull(candidates, "candidates must not be null");
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(position, "position must not be null");
        board.getPiece(position)
                .orElseThrow(() -> new IllegalArgumentException("position must hold a piece"));
        Set<Position> destinations = new HashSet<>(candidates.from(board, position));
        if (isWhiteKingSideReady(board, position)) {
            destinations.add(WHITE_KING_SIDE_DESTINATION);
        }
        if (isWhiteQueenSideReady(board, position)) {
            destinations.add(WHITE_QUEEN_SIDE_DESTINATION);
        }
        if (isBlackKingSideReady(board, position)) {
            destinations.add(BLACK_KING_SIDE_DESTINATION);
        }
        if (isBlackQueenSideReady(board, position)) {
            destinations.add(BLACK_QUEEN_SIDE_DESTINATION);
        }
        return Set.copyOf(destinations);
    }

    private static boolean isBlackQueenSideReady(Board board, Position position) {
        if (board.getPiece(position).filter(BLACK_KING::equals).isEmpty()) {
            return false;
        }
        if (!BLACK_KING_HOME.equals(position)) {
            return false;
        }
        return board.getPiece(BLACK_QUEEN_ROOK_HOME).filter(BLACK_ROOK::equals).isPresent();
    }

    private static boolean isBlackKingSideReady(Board board, Position position) {
        if (board.getPiece(position).filter(BLACK_KING::equals).isEmpty()) {
            return false;
        }
        if (!BLACK_KING_HOME.equals(position)) {
            return false;
        }
        return board.getPiece(BLACK_KING_ROOK_HOME).filter(BLACK_ROOK::equals).isPresent();
    }

    private static boolean isWhiteQueenSideReady(Board board, Position position) {
        if (!WHITE_KING_HOME.equals(position)) {
            return false;
        }
        if (board.getPiece(position).filter(WHITE_KING::equals).isEmpty()) {
            return false;
        }
        return board.getPiece(WHITE_QUEEN_ROOK_HOME).filter(WHITE_ROOK::equals).isPresent();
    }

    private static boolean isWhiteKingSideReady(Board board, Position position) {
        if (!WHITE_KING_HOME.equals(position)) {
            return false;
        }
        if (board.getPiece(position).filter(WHITE_KING::equals).isEmpty()) {
            return false;
        }
        return board.getPiece(WHITE_KING_ROOK_HOME).filter(WHITE_ROOK::equals).isPresent();
    }
}
