package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class SafeMovesTest {
    private final SafeMoves safeMoves = new SafeMoves(new PieceMoves()::from);

    @Test
    public void constructor_nullCandidates_throwsNullPointerException() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new SafeMoves(null));

        assertEquals("candidates must not be null", exception.getMessage());
    }

    @Test
    public void from_kingNotThreatened_keepsEveryCandidate() {
        Board board = Board.createStandard();

        assertEquals(Set.of(at(5, 4), at(4, 4)), safeMoves.from(board, at(6, 4)));
    }

    @Test
    public void from_pinnedWhiteRook_staysOnPinLine() {
        Board board = whiteRookPinnedOnFile();

        assertEquals(Set.of(at(5, 4), at(4, 4), at(3, 4), at(2, 4), at(1, 4), at(0, 4)),
                safeMoves.from(board, at(6, 4)));
    }

    private static Board whiteRookPinnedOnFile() {
        Board board = new Board();
        board.placePiece(at(7, 4), new Piece(KING, WHITE));
        board.placePiece(at(6, 4), new Piece(ROOK, WHITE));
        board.placePiece(at(0, 4), new Piece(ROOK, BLACK));
        return board;
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
