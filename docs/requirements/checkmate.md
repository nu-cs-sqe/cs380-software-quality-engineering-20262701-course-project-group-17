# Checkmate

Issue: [#49 feature: detect checkmate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/49)

## User Story

As a player, I want the game to detect checkmate, so that the game ends with the correct winner.

## Definitions

- Checkmate occurs when the player whose turn it is is in check and has no legal move.
- A legal move is a move returned by `SafeMoves`, so it must leave the moving player's king safe.
- A legal escape may move the king, capture the checking piece, or block the checking line.
- A side with no legal move whose king is not in check is not checkmated.

## Acceptance Criteria

- Checkmate is detected only when the current player is in check and has no legal move.
- A legal king move, capture of the attacker, or block of the attack prevents checkmate.
- A side with no legal move but no check is not declared checkmated.
- Checkmate works for either color and records the player who made the mating move as the winner.
- A checkmate result has reason `CHECKMATE`.
- Once checkmate ends the game, no piece can be selected or moved.
- Ending the game clears the selection and highlights while preserving the final board.
- Legal-move availability reuses the configured `LegalMoves`; it does not duplicate movement or king-safety rules.

## Use Case: Detect Checkmate After a Move

### Actor

The player who has just completed a legal move.

### Preconditions

- The game is still active.
- The move is one of the selected piece's legal highlighted moves.
- The board contains exactly one king of each color.

### Main Flow

1. The game executes the move, including any normal or en passant capture.
2. If the moved pawn reached its last row, the game completes its promotion.
3. The game clears the selection and passes the turn.
4. The game scans every piece of the new current color using the configured legal-move rules.
5. No legal move is available.
6. `CheckDetector` reports that the new current player's king is in check.
7. The game ends with the opponent as winner and reason `CHECKMATE`.
8. The final board remains unchanged by the detection.

### Alternate Flow 5.a: A Legal Move Exists

1. The scan stops as soon as one legal move is found.
2. The game remains active.

### Alternate Flow 6.a: No Legal Move but No Check

1. `CheckDetector` reports that the new current player's king is not in check.
2. The game does not declare checkmate.
3. Stalemate handling is deferred to issue #50.

### Postconditions

- On checkmate, the final move, capture, en passant state, and promotion remain on the board.
- On checkmate, later board clicks do nothing.
- When checkmate is not present, play continues with the new current player.

## Out of Scope

- `EndReason.STALEMATE` and the stalemate draw result belong to issue #50.
- Checkmate/stalemate status text, localized resource keys, and Swing behavior belong to UI integration work.
- Castling and unrelated game features are unchanged.
