# Stalemate

Issue: [#50 feature: detect stalemate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/50)

## User Story

As a player, I want the game to detect stalemate, so that a position with no legal move and no check ends as a draw.

## Definitions

- Stalemate occurs when the player whose turn it is has no legal move and is not in check.
- A legal move is a move returned by the configured `LegalMoves` implementation (`SafeMoves` in real play).
- A side with at least one legal move is not stalemated.
- A side with no legal move whose king is in check is checkmated, not stalemated.

## Acceptance Criteria

- Stalemate is detected only when the current player has no legal move and is not in check.
- One remaining legal move prevents stalemate.
- No legal move while in check remains checkmate.
- A check with a legal escape remains active.
- Stalemate works when either color is the player to move.
- Stalemate ends the game as a draw with no winner and reason `STALEMATE`.
- Ending the game clears selection and highlights while preserving the final board.
- Once stalemate ends the game, later clicks cannot select or move a piece.
- Detection reuses the existing whole-board legal-move query and `CheckDetector`.

## Use Case: Detect Stalemate After a Move

### Actor

The player who has just completed a legal move.

### Preconditions

- The game is active.
- The move is one of the selected piece's legal highlighted moves.
- The board contains exactly one king of each color.

### Main Flow

1. The game executes the move, including any normal or en passant capture.
2. If the moved pawn reached its last row, the game completes its promotion.
3. The game clears the selection and passes the turn.
4. The game queries legal-move availability for the new current player.
5. No legal move is available.
6. `CheckDetector` reports that the current player is not in check.
7. The game ends with `GameResult.draw(EndReason.STALEMATE)`.
8. The completed final position remains on the board.

### Alternate Flow 5.a: A Legal Move Exists

1. The game remains active.
2. No stalemate result is created.

### Alternate Flow 6.a: The Current Player Is in Check

1. The existing checkmate path ends the game with the opponent as winner.
2. No stalemate result is created.

### Postconditions

- A stalemate result has no winner and reason `STALEMATE`.
- Selection and highlights are empty.
- The completed final board remains visible.
- Later clicks do nothing.

## Out of Scope

- Checkmate remains defined by issue #49.
- Status text, resource keys, and Swing behavior remain UI integration work.
- Castling and unrelated rules are unchanged.
