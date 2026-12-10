# Design: Castling

This design implements issue [#51 feature: castle](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51) in two stacked pull requests.

## Domain Responsibilities

| Class | Responsibility | Delivery |
|-------|----------------|----------|
| `CastlingSide` | Names the independent `KING_SIDE` and `QUEEN_SIDE` rights. | Rules PR |
| `Board` | Owns four permanent castling rights, revokes them after king/home-rook movement or loss, and copies them by value. | Rules PR |
| `CastlingMoves` | Decorates an existing `LegalMoves`, adding eligible and safe castling destinations without changing the board. | Rules PR |
| `MoveExecutor` | Validates castling attempts and executes the rook and king as one move. | Integration PR |
| `SafeMoves` | Simulates every candidate through `MoveExecutor` on a board copy, including both pieces during castling. | Integration PR |
| `PieceSelection` / `LegalMoves.hasAnyFor` | Use one configured pipeline for highlights and whole-board end-game scans. | Integration PR |
| `Turn` | Executes the highlighted move through `MoveExecutor`, clears selection and passes the turn once. | Integration PR |

## Dependency Direction

```text
PieceMoves
    -> CastlingMoves
        -> SafeMoves
            -> PieceSelection
                -> Turn and LegalMoves.hasAnyFor

CheckDetector -> PieceMoves
```

`CheckDetector` deliberately keeps its private, ordinary `PieceMoves`. Castling asks `CheckDetector` whether the king's current, transit and destination squares are attacked. Injecting castling candidates back into attack generation would create recursion and would give an incorrect definition of attack.

The standard `PieceSelection(Board)` constructor builds this pipeline:

```java
LegalMoves legalMoves = new SafeMoves(
        new CastlingMoves(new PieceMoves()::from));
```

The constructor that accepts a `LegalMoves` remains available for callers that supply their own candidates. `Turn` uses its `PieceSelection` both to get highlights and to scan for legal replies after a move.

## Permanent Rights

`Board` starts with one right for each color and side. A candidate still requires the correct king and rook on their home squares, so a sparse test board does not become castle-ready merely because its historical right is present.

Rights are revoked only after a Board operation has passed all validation:

- any successful king move or loss revokes both rights for that king's color;
- a home rook move, capture, removal or overwrite revokes its side's right;
- `placePiece` never grants a right, so returning or replacing a piece cannot restore one;
- a rejected move changes neither rights nor `lastMove`.

`Board.copy()` copies the four values. No mutable rights object is shared by the two boards.

## Read-only Candidate Evaluation

`CastlingMoves` first obtains the wrapped candidates. For each applicable side it checks the Board right, home king and rook, every intervening square, and attacks on the king path. It checks the current square on the original board. On a fresh `Board.copy()`, it moves the king to the transit square and checks for attacks there. On a separate copy, it checks the king at its destination after both pieces have moved. The query leaves the original board, last move and rights intact.

## Execution and End-game Scans

`MoveExecutor` checks a direct castling attempt before writing to the board. Castling shares the same rule checks and two-piece state transition with candidate evaluation. The rook moves first and the king moves last, so `Board.lastMove` records the king's two-square move. The executor returns an empty capture and `Turn` completes the usual selection and turn updates.

A legal castle guarantees that the king could make an ordinary one-square move to the transit square. An unrestricted legal position therefore always has another move when castling is available. End-game tests use a controlled ordinary candidate delegate to isolate castling and exercise the actual castling, safety, selection and end-game logic. A separate opening played from the standard board exercises the unrestricted pipeline.

## UI Boundary

The integration branch's base has no Swing gameplay composition root. When the Swing integration from PR #64 is available in the stack, wire `MainView` to the standard `PieceSelection(Board)` pipeline. Verify that a king click highlights a legal castle, a destination click refreshes both pieces and passes the turn once, and an illegal castle is absent from the highlights. Keep the integration PR in draft and track it as part of #51 until that wiring is verified.
