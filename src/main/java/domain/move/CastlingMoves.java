package domain.move;

import domain.*;
import domain.piece.*;

import java.util.*;

public final class CastlingMoves implements LegalMoves {
    private static final int BLACK_HOME_ROW = 0;
    private static final int WHITE_HOME_ROW = 7;
    private static final int KING_HOME_COLUMN = 4;
    private static final int CASTLING_DISTANCE = 2;
    private static final int QUEEN_ROOK_HOME_COLUMN = 0;
    private static final int KING_ROOK_HOME_COLUMN = 7;
    private static final int KING_SIDE_TRANSIT_COLUMN = 5;
    private static final int QUEEN_SIDE_ROOK_PATH_COLUMN = 1;
    private static final int QUEEN_SIDE_TRANSIT_COLUMN = 3;
    private static final int QUEEN_SIDE_DESTINATION_COLUMN = 2;
    private static final int KING_SIDE_DESTINATION_COLUMN = 6;
    private static final Map<PieceColor, Integer> HOME_ROWS = Map.of(
            PieceColor.WHITE, WHITE_HOME_ROW,
            PieceColor.BLACK, BLACK_HOME_ROW);
    private static final Map<CastlingSide, Integer> ROOK_HOME_COLUMNS = Map.of(
            CastlingSide.KING_SIDE, KING_ROOK_HOME_COLUMN,
            CastlingSide.QUEEN_SIDE, QUEEN_ROOK_HOME_COLUMN);
    private static final Map<CastlingSide, Integer> TRANSIT_COLUMNS = Map.of(
            CastlingSide.KING_SIDE, KING_SIDE_TRANSIT_COLUMN,
            CastlingSide.QUEEN_SIDE, QUEEN_SIDE_TRANSIT_COLUMN);
    private static final Map<CastlingSide, Integer> DESTINATION_COLUMNS = Map.of(
            CastlingSide.KING_SIDE, KING_SIDE_DESTINATION_COLUMN,
            CastlingSide.QUEEN_SIDE, QUEEN_SIDE_DESTINATION_COLUMN);
    private static final CheckDetector CHECK_DETECTOR = new CheckDetector();
    private static final List<Castle> CASTLES = List.of(
            new Castle(PieceColor.WHITE, CastlingSide.KING_SIDE),
            new Castle(PieceColor.WHITE, CastlingSide.QUEEN_SIDE),
            new Castle(PieceColor.BLACK, CastlingSide.KING_SIDE),
            new Castle(PieceColor.BLACK, CastlingSide.QUEEN_SIDE));

    private final LegalMoves candidates;

    public CastlingMoves(LegalMoves candidates) {
        this.candidates = Objects.requireNonNull(candidates, "candidates must not be null");
    }

    static boolean executeIfCastling(Board board, Move move) {
        if (!isCastlingAttempt(board, move)) {
            return false;
        }
        Castle readyCastle = CASTLES.stream()
                .filter(castle -> castle.destination.equals(move.getTo()))
                .filter(castle -> castle.isReady(board, move.getFrom()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("move is not a legal castle"));
        readyCastle.execute(board);
        return true;
    }

    private static boolean isCastlingAttempt(Board board, Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        return from.getRow() == to.getRow()
                && Math.abs(to.getCol() - from.getCol()) == CASTLING_DISTANCE
                && board.getPiece(from).filter(piece -> piece.getType() == PieceType.KING).isPresent();
    }

    @Override
    public Set<Position> from(Board board, Position position) {
        Objects.requireNonNull(board, "board must not be null");
        Objects.requireNonNull(position, "position must not be null");
        requirePiece(board, position);
        Set<Position> destinations = new HashSet<>(candidates.from(board, position));
        for (Castle castle : CASTLES) {
            if (castle.isReady(board, position)) {
                destinations.add(castle.destination);
            }
        }
        return Set.copyOf(destinations);
    }

    private static void requirePiece(Board board, Position position) {
        if (board.isEmpty(position)) {
            throw new IllegalArgumentException("position must hold a piece");
        }
    }

    private static final class Castle {
        private final Position kingHome;
        private final Position rookHome;
        private final Position transit;
        private final Position destination;
        private final Piece king;
        private final Piece rook;
        private final PieceColor color;
        private final CastlingSide side;

        private Castle(PieceColor color, CastlingSide side) {
            this.color = color;
            this.side = side;
            int homeRow = HOME_ROWS.get(color);
            int rookColumn = ROOK_HOME_COLUMNS.get(side);
            int transitColumn = TRANSIT_COLUMNS.get(side);
            int destinationColumn = DESTINATION_COLUMNS.get(side);
            kingHome = new Position(homeRow, KING_HOME_COLUMN);
            rookHome = new Position(homeRow, rookColumn);
            transit = new Position(homeRow, transitColumn);
            destination = new Position(homeRow, destinationColumn);
            king = new Piece(PieceType.KING, color);
            rook = new Piece(PieceType.ROOK, color);
        }

        private boolean isReady(Board board, Position position) {
            if (board.getPiece(position).filter(king::equals).isEmpty()) {
                return false;
            }
            if (!kingHome.equals(position)) {
                return false;
            }
            if (!board.hasCastlingRight(color, side)) {
                return false;
            }
            if (CHECK_DETECTOR.isInCheck(board, color)) {
                return false;
            }
            return board.getPiece(rookHome).filter(rook::equals).isPresent()
                    && isPathClear(board)
                    && isKingSafeAt(board, transit)
                    && isDestinationSafe(board);
        }

        private boolean isPathClear(Board board) {
            if (side == CastlingSide.KING_SIDE) {
                return board.isEmpty(transit) && board.isEmpty(destination);
            }
            Position rookPath = new Position(kingHome.getRow(), QUEEN_SIDE_ROOK_PATH_COLUMN);
            return board.isEmpty(rookPath) && board.isEmpty(destination) && board.isEmpty(transit);
        }

        private boolean isKingSafeAt(Board board, Position position) {
            Board afterMove = board.copy();
            afterMove.movePiece(kingHome, position);
            return !CHECK_DETECTOR.isInCheck(afterMove, color);
        }

        private boolean isDestinationSafe(Board board) {
            Board afterCastle = board.copy();
            execute(afterCastle);
            return !CHECK_DETECTOR.isInCheck(afterCastle, color);
        }

        private void execute(Board board) {
            board.movePiece(rookHome, transit);
            board.movePiece(kingHome, destination);
        }
    }
}
