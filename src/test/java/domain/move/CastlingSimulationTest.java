package domain.move;

import domain.*;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.*;

import static domain.piece.PieceColor.WHITE;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class CastlingSimulationTest {
    private static final Position E1 = new Position(7, 4);
    private static final Position F1 = new Position(7, 5);
    private static final Position G1 = new Position(7, 6);
    private static final Position H1 = new Position(7, 7);
    private static final Piece WHITE_KING = new Piece(KING, WHITE);
    private static final Piece WHITE_ROOK = new Piece(ROOK, WHITE);

    @Test
    public void from_castleReady_checksCompleteDestinationPosition() {
        RecordingBoard board = castleBoard();
        CastlingMoves rules = new CastlingMoves((ignoredBoard, position) -> Set.of());

        assertEquals(Set.of(G1), rules.from(board, E1));
        assertCastlePosition(board.latestCopy);
    }

    @Test
    public void from_castleCandidate_simulatesKingAndRookOnCopy() {
        RecordingBoard board = castleBoard();
        SafeMoves rules = new SafeMoves((ignoredBoard, position) -> Set.of(G1));

        assertEquals(Set.of(G1), rules.from(board, E1));

        assertCastlePosition(board.latestCopy);
        assertEquals(Optional.of(WHITE_KING), board.getPiece(E1));
        assertEquals(Optional.of(WHITE_ROOK), board.getPiece(H1));
        assertTrue(board.isEmpty(F1));
        assertTrue(board.isEmpty(G1));
    }

    private static void assertCastlePosition(Board board) {
        assertEquals(Optional.of(WHITE_KING), board.getPiece(G1));
        assertEquals(Optional.of(WHITE_ROOK), board.getPiece(F1));
        assertTrue(board.isEmpty(E1));
        assertTrue(board.isEmpty(H1));
    }

    private static RecordingBoard castleBoard() {
        RecordingBoard board = new RecordingBoard();
        board.placePiece(E1, WHITE_KING);
        board.placePiece(H1, WHITE_ROOK);
        return board;
    }

    private static final class RecordingBoard extends Board {
        private Board latestCopy;

        @Override
        public Board copy() {
            latestCopy = super.copy();
            return latestCopy;
        }
    }
}
