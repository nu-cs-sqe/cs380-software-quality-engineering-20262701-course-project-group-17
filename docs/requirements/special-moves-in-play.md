# En Passant and Promotion During Play

Issues: [#23 feature: capture en passant](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/23) and [#24 feature: promote a pawn](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/24)

The rules for both moves were built in `EnPassant` and `Promotion`, but nothing used them during a game. This connects them to `Board`, `PieceMoves`, `SafeMoves` and `Turn`, so a real game offers and plays both moves.

## User Story

As a player, I want en passant and promotion to work when I play a game, so that pawn play follows the full rules.

## Acceptance Criteria

- The board remembers the last move made on it.
- When an opponent's pawn has just moved two squares and landed beside my pawn, my pawn's highlighted moves include the en passant square.
- Moving there removes the opponent's pawn from its own square and records it as captured.
- En passant is not offered if it would leave my own king in check, including when removing both pawns opens a line to my king.
- When my pawn reaches the last row, by moving or by capturing, the game asks which piece I want: queen, rook, bishop or knight. The pawn is replaced by that piece, in my color.
- If no way of choosing is supplied, the pawn becomes a queen.

## Use Case: Promote During Play

### Actor

The player whose turn it is.

### Main Flow

1. The player moves a pawn onto its last row.
2. The game asks the promotion chooser which piece to promote to, giving it the player's color.
3. The game replaces the pawn with the chosen piece.
4. The turn passes to the other player.

### Postconditions

- The new piece is on the pawn's destination square, in the pawn's color.

## Out of scope

The Swing dialog that asks the player is a separate PR.
