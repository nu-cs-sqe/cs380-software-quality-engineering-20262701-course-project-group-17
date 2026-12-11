package domain;

import domain.piece.*;

import java.util.*;

public class Board {
    private static final int BLACK_BACK_RANK_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_BACK_RANK_ROW = 7;
    private static final int QUEEN_SIDE_ROOK_COL = 0;
    private static final int KING_SIDE_ROOK_COL = 7;
    private static final Map<PieceColor, Map<Position, CastlingSide>> ROOK_HOME_SIDES = Map.of(
            PieceColor.WHITE, rookHomeSides(WHITE_BACK_RANK_ROW),
            PieceColor.BLACK, rookHomeSides(BLACK_BACK_RANK_ROW));
    private static final PieceType[] BACK_RANK = {
        PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
        PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    private final Piece[][] grid = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];
    private final Map<PieceColor, EnumSet<CastlingSide>> castlingRights = new EnumMap<>(PieceColor.class);
    private Move lastMove;

    public Board() {
        for (PieceColor color : PieceColor.values()) {
            castlingRights.put(color, EnumSet.allOf(CastlingSide.class));
        }
    }

    private static Map<Position, CastlingSide> rookHomeSides(int backRankRow) {
        return Map.of(
                new Position(backRankRow, QUEEN_SIDE_ROOK_COL), CastlingSide.QUEEN_SIDE,
                new Position(backRankRow, KING_SIDE_ROOK_COL), CastlingSide.KING_SIDE);
    }

    public static Board createStandard() {
        Board board = new Board();
        board.fillBackRank(BLACK_BACK_RANK_ROW, PieceColor.BLACK);
        board.fillPawnRow(BLACK_PAWN_ROW, PieceColor.BLACK);
        board.fillPawnRow(WHITE_PAWN_ROW, PieceColor.WHITE);
        board.fillBackRank(WHITE_BACK_RANK_ROW, PieceColor.WHITE);
        return board;
    }

    private void fillBackRank(int row, PieceColor color) {
        for (int col = 0; col < Position.BOARD_SIZE; col++) {
            placePiece(new Position(row, col), new Piece(BACK_RANK[col], color));
        }
    }

    private void fillPawnRow(int row, PieceColor color) {
        for (int col = 0; col < Position.BOARD_SIZE; col++) {
            placePiece(new Position(row, col), new Piece(PieceType.PAWN, color));
        }
    }

    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            copy.grid[row] = grid[row].clone();
        }
        copy.lastMove = lastMove;
        for (PieceColor color : PieceColor.values()) {
            copy.castlingRights.put(color, EnumSet.copyOf(castlingRights.get(color)));
        }
        return copy;
    }

    public Optional<Move> getLastMove() {
        return Optional.ofNullable(lastMove);
    }

    public boolean hasCastlingRight(PieceColor color, CastlingSide side) {
        Objects.requireNonNull(color, "color must not be null");
        Objects.requireNonNull(side, "side must not be null");
        return castlingRights.get(color).contains(side);
    }

    public boolean isEmpty(Position position) {
        return getPiece(position).isEmpty();
    }

    public Optional<Piece> getPiece(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        return Optional.ofNullable(grid[position.getRow()][position.getCol()]);
    }

    public void placePiece(Position position, Piece piece) {
        Objects.requireNonNull(position, "position must not be null");
        Objects.requireNonNull(piece, "piece must not be null");
        losePieceAt(position);
        grid[position.getRow()][position.getCol()] = piece;
    }

    public Optional<Piece> movePiece(Position from, Position to) {
        requireDifferentPositions(from, to);
        Piece piece = getPiece(from).orElseThrow(() -> new IllegalArgumentException("from must hold a piece"));
        Optional<Piece> captured = getPiece(to);
        requireNotSameColor(piece, captured);
        losePieceAt(to);
        losePieceAt(from);
        grid[to.getRow()][to.getCol()] = piece;
        lastMove = new Move(from, to);
        return captured;
    }

    private static void requireDifferentPositions(Position from, Position to) {
        Objects.requireNonNull(from, "from must not be null");
        Objects.requireNonNull(to, "to must not be null");
        if (from.equals(to)) {
            throw new IllegalArgumentException("from and to must be different");
        }
    }

    private static void requireNotSameColor(Piece moving, Optional<Piece> captured) {
        if (captured.filter(moving::isSameColorAs).isPresent()) {
            throw new IllegalArgumentException("to must not hold a piece of the same color");
        }
    }

    public Optional<Piece> removePiece(Position position) {
        return losePieceAt(position);
    }

    private Optional<Piece> losePieceAt(Position position) {
        Optional<Piece> lost = getPiece(position);
        lost.ifPresent(piece -> revokeRightsForLoss(piece, position));
        grid[position.getRow()][position.getCol()] = null;
        return lost;
    }

    private void revokeRightsForLoss(Piece piece, Position position) {
        if (piece.getType() == PieceType.KING) {
            castlingRights.get(piece.getColor()).clear();
            return;
        }
        if (piece.getType() == PieceType.ROOK) {
            revokeHomeRookRight(piece, position);
        }
    }

    private void revokeHomeRookRight(Piece piece, Position position) {
        Optional.ofNullable(ROOK_HOME_SIDES.get(piece.getColor()).get(position))
                .ifPresent(castlingRights.get(piece.getColor())::remove);
    }
}
