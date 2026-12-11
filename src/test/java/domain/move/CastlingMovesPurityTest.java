package domain.move;

import domain.Board;
import domain.CastlingSide;
import domain.Move;
import domain.Position;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static domain.piece.PieceColor.BLACK;
import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.KING;
import static domain.piece.PieceType.ROOK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class CastlingMovesPurityTest {
    private final CastlingMoves moves = new CastlingMoves((board, position) -> Set.of());

    @Test
    public void from_castleQuery_leavesEverySquareUnchanged() {
        Board board = boardWithLastMoveAndMixedRights();
        List<Optional<Piece>> before = snapshot(board);

        moves.from(board, at(7, 4));

        assertEquals(before, snapshot(board));
    }

    @Test
    public void from_castleQuery_leavesLastMoveUnchanged() {
        Board board = boardWithLastMoveAndMixedRights();
        Move before = board.getLastMove().orElseThrow();

        moves.from(board, at(7, 4));

        assertSame(before, board.getLastMove().orElseThrow());
    }

    @Test
    public void from_castleQuery_leavesRightsUnchanged() {
        Board board = boardWithLastMoveAndMixedRights();
        List<Boolean> before = castlingRights(board);

        moves.from(board, at(7, 4));

        assertEquals(before, castlingRights(board));
    }

    private static Board boardWithLastMoveAndMixedRights() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(7, 0), new Piece(ROOK, WHITE));
        board.placePiece(at(7, 7), new Piece(ROOK, WHITE));
        board.movePiece(at(7, 0), at(6, 0));
        board.movePiece(at(6, 0), at(7, 0));
        return board;
    }

    private static List<Optional<Piece>> snapshot(Board board) {
        List<Optional<Piece>> pieces = new ArrayList<>();
        for (int row = 0; row < Position.BOARD_SIZE; row++) {
            for (int col = 0; col < Position.BOARD_SIZE; col++) {
                pieces.add(board.getPiece(at(row, col)));
            }
        }
        return List.copyOf(pieces);
    }

    private static List<Boolean> castlingRights(Board board) {
        return List.of(
                board.hasCastlingRight(WHITE, CastlingSide.KING_SIDE),
                board.hasCastlingRight(WHITE, CastlingSide.QUEEN_SIDE),
                board.hasCastlingRight(BLACK, CastlingSide.KING_SIDE),
                board.hasCastlingRight(BLACK, CastlingSide.QUEEN_SIDE));
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
