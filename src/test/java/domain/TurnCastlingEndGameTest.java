package domain;

import domain.move.*;
import domain.piece.Piece;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static domain.piece.PieceColor.*;
import static domain.piece.PieceType.*;
import static org.junit.jupiter.api.Assertions.*;

public class TurnCastlingEndGameTest {
    private static final Position E8 = new Position(0, 4);
    private static final Position G8 = new Position(0, 6);
    private static final Position H8 = new Position(0, 7);
    private static final Position C1 = new Position(7, 2);

    @Test
    public void click_onlyCastleCandidate_doesNotEndGame() {
        Board board = boardWithBlackCastle();
        LegalMoves rules = isolatedRules();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);

        moveWhiteRook(turn, new Position(7, 3));
        turn.click(E8);

        assertTrue(rules.hasAnyFor(board, BLACK));
        assertTrue(rules.from(board, H8).isEmpty());
        assertTrue(turn.getResult().isEmpty());
        assertEquals(Set.of(G8), selection.getHighlights());
    }

    @Test
    public void click_checkedCastleCandidate_endsInCheckmate() {
        assertCastleExcludedAfterRookMove(new Position(7, 4), EndReason.CHECKMATE);
    }

    private static void assertCastleExcludedAfterRookMove(Position destination, EndReason reason) {
        Board board = boardWithBlackCastle();
        LegalMoves rules = isolatedRules();
        PieceSelection selection = new PieceSelection(board, rules);
        Turn turn = new Turn(board, selection);
        assertEquals(Set.of(G8), rules.from(board, E8));

        moveWhiteRook(turn, destination);

        assertFalse(rules.hasAnyFor(board, BLACK));
        assertEquals(reason, turn.getResult().orElseThrow().getReason());
    }

    @Test
    public void click_attackedCastleTransit_endsInStalemate() {
        assertCastleExcludedAfterRookMove(new Position(7, 5), EndReason.STALEMATE);
    }

    @Test
    public void click_attackedCastleDestination_endsInStalemate() {
        assertCastleExcludedAfterRookMove(new Position(7, 6), EndReason.STALEMATE);
    }

    @Test
    public void click_castleAndOrdinaryMoveAvailable_keepsGameActive() {
        Board board = boardWithBlackCastle();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        moveWhiteRook(turn, new Position(7, 3));
        turn.click(E8);

        assertTrue(turn.getResult().isEmpty());
        assertTrue(selection.getHighlights().contains(F8));
        assertTrue(selection.getHighlights().contains(G8));
    }

    private static final Position F8 = new Position(0, 5);

    @Test
    public void click_attackedCastle_omitsHighlight() {
        Board board = boardWithBlackCastle();
        PieceSelection selection = new PieceSelection(board);
        Turn turn = new Turn(board, selection);

        moveWhiteRook(turn, new Position(7, 6));
        turn.click(E8);

        assertTrue(turn.getResult().isEmpty());
        assertTrue(selection.getHighlights().contains(F8));
        assertFalse(selection.getHighlights().contains(G8));
    }

    private static Board boardWithBlackCastle() {
        Board board = new Board();
        board.placePiece(E8, new Piece(KING, BLACK));
        board.placePiece(H8, new Piece(ROOK, BLACK));
        board.placePiece(new Position(7, 0), new Piece(KING, WHITE));
        board.placePiece(C1, new Piece(ROOK, WHITE));
        return board;
    }

    private static LegalMoves isolatedRules() {
        PieceMoves ordinary = new PieceMoves();
        LegalMoves candidates = (board, from) -> board.getPiece(from).orElseThrow().getColor() == WHITE
                ? ordinary.from(board, from) : Set.of();
        return new SafeMoves(new CastlingMoves(candidates));
    }

    private static void moveWhiteRook(Turn turn, Position destination) {
        turn.click(C1);
        turn.click(destination);
    }
}
