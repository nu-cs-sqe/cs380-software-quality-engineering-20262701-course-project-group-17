package domain;

import domain.move.PieceMoves;
import domain.piece.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class TurnSpecialMovesTest {
    private static final Piece WHITE_PAWN = new Piece(PieceType.PAWN, PieceColor.WHITE);
    private static final Piece BLACK_PAWN = new Piece(PieceType.PAWN, PieceColor.BLACK);

    @Test
    public void click_enPassant_capturesPawnBeside() {
        Board board = Board.createStandard();
        Turn turn = new Turn(board, realSelection(board));

        play(turn, at(6, 4), at(4, 4));
        play(turn, at(1, 0), at(2, 0));
        play(turn, at(4, 4), at(3, 4));
        play(turn, at(1, 3), at(3, 3));
        play(turn, at(3, 4), at(2, 3));

        assertEquals(Optional.of(WHITE_PAWN), board.getPiece(at(2, 3)));
        assertTrue(board.isEmpty(at(3, 3)));
        assertEquals(List.of(BLACK_PAWN), turn.getCapturedBy(PieceColor.WHITE));
        assertEquals(PieceColor.BLACK, turn.getCurrentColor());
    }

    @Test
    public void click_noChooserGiven_promotesToQueen() {
        Board board = whitePawnAboutToPromote();
        Turn turn = new Turn(board, realSelection(board));

        play(turn, at(1, 0), at(0, 0));

        assertEquals(Optional.of(new Piece(PieceType.QUEEN, PieceColor.WHITE)), board.getPiece(at(0, 0)));
    }

    @Test
    public void click_whitePawnReachesLastRow_promotesToChosenPiece() {
        Board board = whitePawnAboutToPromote();
        RecordingChooser chooser = new RecordingChooser(PieceType.KNIGHT);
        Turn turn = new Turn(board, realSelection(board), chooser);

        play(turn, at(1, 0), at(0, 0));

        assertEquals(Optional.of(new Piece(PieceType.KNIGHT, PieceColor.WHITE)), board.getPiece(at(0, 0)));
        assertEquals(List.of(PieceColor.WHITE), chooser.askedFor);
    }

    private static Board whitePawnAboutToPromote() {
        Board board = boardWithKings();
        board.placePiece(at(1, 0), WHITE_PAWN);
        return board;
    }

    private static Board boardWithKings() {
        Board board = new Board();
        board.placePiece(at(7, 7), new Piece(PieceType.KING, PieceColor.WHITE));
        board.placePiece(at(0, 7), new Piece(PieceType.KING, PieceColor.BLACK));
        return board;
    }

    private static final class RecordingChooser implements PromotionChooser {
        private final PieceType choice;
        private final List<PieceColor> askedFor = new ArrayList<>();

        RecordingChooser(PieceType choice) {
            this.choice = choice;
        }

        @Override
        public PieceType choose(PieceColor color) {
            askedFor.add(color);
            return choice;
        }
    }

    private static PieceSelection realSelection(Board board) {
        return new PieceSelection(board, new SafeMoves(new PieceMoves()::from));
    }

    private static void play(Turn turn, Position from, Position to) {
        turn.click(from);
        turn.click(to);
    }

    private static Position at(int row, int col) {
        return new Position(row, col);
    }
}
