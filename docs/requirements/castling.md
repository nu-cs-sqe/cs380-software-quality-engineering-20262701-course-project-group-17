# Castling

Issue: [#51 feature: castle](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51)

## User Story

As a player, I want to castle when all conditions are satisfied, so that I can protect my king and develop my rook.

## Definitions

- White's home rank is row 7 and Black's is row 0. Each king starts on column 4.
- A kingside castle moves the king to column 6 and the rook from column 7 to column 5.
- A queenside castle moves the king to column 2 and the rook from column 0 to column 3.
- Each color has independent, permanent kingside and queenside castling rights. A lost right is never restored by returning or replacing a piece.
- A square is attacked according to pseudo-attack semantics. An attacking piece still attacks a square when moving it would expose its own king.
- The king's current, transit and destination squares are the only squares whose attacks restrict castling. An attack on the rook or on the queenside b-file square does not.

## Acceptance Criteria

- White and Black can castle on either side when every condition is satisfied.
- The moving piece is that color's king on its original home square and the king has never moved.
- The participating piece is a same-color rook on its corresponding original home square and that rook has never moved.
- Every square between the king and rook is empty: columns 5 and 6 on the kingside; columns 1, 2 and 3 on the queenside.
- Castling is unavailable while the king is in check, through an attacked transit square, or into an attacked destination.
- A king move permanently removes both rights for that color.
- Moving or losing one home rook permanently removes only that side's right.
- Capturing or explicitly removing a rook on its home square removes that right before another rook can be placed there.
- An unrelated successful move and every rejected move leave all castling rights unchanged.
- `Board.copy()` preserves all four rights and later changes to either board do not change the other.
- Asking for castling candidates does not change any square, the last move, or any castling right.
- Castling candidates decorate the existing candidate source, preserving ordinary moves without duplicates.
- A legal castle moves the king and rook as one move, records the king move as the board's last move, captures nothing and passes the turn once.
- Selection and end-game scanning use the same rules. An available castle counts as a legal move, and a castle blocked by check or an attack on the king's path is omitted from both.
- A rejected direct castling attempt leaves both pieces, the last move and castling rights intact.

## Use Case: List Castling Candidates

### Actor

The legal-move pipeline, asking for moves from a selected square.

### Preconditions

- The square holds a piece.

### Main Flow

1. The system obtains the piece's existing movement candidates.
2. If the piece is a king on its home square, the system examines each side independently.
3. The system verifies the permanent right and the corresponding same-color home rook.
4. The system verifies that every intervening square is empty.
5. The system verifies that the king is safe on its current, transit and destination squares.
6. The system adds the castling destination and returns an unmodifiable set containing ordinary and castling candidates.

### Alternate Flow

- If any condition for one side fails, that side's destination is omitted without affecting the other side.
- A non-king receives only the wrapped candidate source's destinations.

### Postconditions

- The board's 64 squares, last move and castling rights are unchanged.

## Use Case: Execute Castling

1. The player chooses a castling destination supplied by the complete legal-move pipeline.
2. The system verifies the castle and moves the corresponding rook and king in one execution.
3. The board records the king's two-square move as the last move.
4. Selection and highlights clear, the capture list stays the same, and the turn changes once.

## Delivery Scope

- `feature/castling-rules` adds these requirements, BVA and design; permanent Board history; and read-only castling candidate rules.
- `feature/castling-integration` executes both pieces and connects the same legal-move pipeline to simulation, selection, end-game scanning and Turn.
- Swing wiring and its click-through acceptance tests are pending the gameplay composition root from PR #64. The UI must highlight only legal castling destinations, show both pieces at their new squares after a castle and reflect one turn change.

## Out of Scope for the Rules PR

Rook execution and the shared gameplay pipeline belong to the second stacked PR. Swing wiring follows once the composition root is available.
