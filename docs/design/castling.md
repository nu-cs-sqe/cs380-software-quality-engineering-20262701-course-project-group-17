# Design: Castling

This design implements issue [#51 feature: castle](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51) in two stacked pull requests.

## Domain Responsibilities

| Class | Responsibility | Delivery |
|-------|----------------|----------|
| `CastlingSide` | Names the independent `KING_SIDE` and `QUEEN_SIDE` rights. | Rules PR |
| `Board` | Owns four permanent castling rights, revokes them after king/home-rook movement or loss, and copies them by value. | Rules PR |
| `CastlingMoves` | Decorates an existing `LegalMoves`, adding eligible and safe castling destinations without changing the board. | Rules PR |
| `MoveExecutor` | Recognizes a king's legal two-square move and moves the corresponding rook in the same execution. | Integration PR |
| `SafeMoves` | Simulates every candidate through `MoveExecutor`, including the complete king-and-rook result after integration. | Integration PR |
| `PieceSelection` / `LegalMoves.hasAnyFor` | Use the same configured pipeline for highlights and whole-board end-game scans. | Integration PR |
| `Turn` | Continues to execute one highlighted move, clear selection and pass the turn once; no castling branch is added here. | Integration PR |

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

The composition used by real play after integration is equivalent to:

```java
LegalMoves legalMoves = new SafeMoves(
        new CastlingMoves(new PieceMoves()::from));
```

## Permanent Rights

`Board` starts with one right for each color and side. A candidate still requires the correct king and rook on their home squares, so a sparse test board does not become castle-ready merely because its historical right is present.

Rights are revoked only after a Board operation has passed all validation:

- any successful king move or removal revokes both rights for that king's color;
- a rook moving from, being captured on, or being removed from its own home square revokes that side only;
- `placePiece` never grants a right, so returning or replacing a piece cannot restore one;
- a rejected move changes neither rights nor `lastMove`.

`Board.copy()` copies the four values. No mutable rights object is shared by the two boards.

## Read-only Candidate Evaluation

`CastlingMoves` first obtains the wrapped candidates. For each applicable side it checks the Board right, home king and rook, every intervening square, and attacks on the king path. Transit and destination checks move only the king on a fresh `Board.copy()` and ask the ordinary `CheckDetector`; the real Board is never changed.

The rules PR intentionally does not move the rook. The integration PR makes `MoveExecutor` the single implementation of the complete king-and-rook state transition, which is then reused by real turns and `SafeMoves` simulations.

## UI Boundary

No unrelated Swing branch is merged or copied into this stack. Once a composition root is available, it must receive the same `PieceMoves -> CastlingMoves -> SafeMoves` instance used for selection, highlights and end-game scanning.
