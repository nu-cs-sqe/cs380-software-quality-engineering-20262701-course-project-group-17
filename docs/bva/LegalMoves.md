# BVA: `domain.LegalMoves`

`LegalMoves` supplies the safe destinations for one piece. For issues
[#49 feature: detect checkmate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/49)
and [#50 feature: detect stalemate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/50),
it also provides `hasAnyFor(Board, PieceColor)`, a shared whole-board query that asks whether one side has at
least one legal move. The query delegates every piece-level decision to the same `LegalMoves` implementation,
so a `SafeMoves` instance keeps its existing check, capture, en passant, and promotion behavior.

## Steps 1-3: Input analysis

| Input / State | Kind | Valid range | Values tested |
|---------------|------|-------------|---------------|
| `board` | reference | non-`null` board | empty board, partial boards, board with a last move, `null` |
| `color` | enum reference | `WHITE` or `BLACK`; non-`null` | both colors, `null` |
| Occupant of a scanned square | partition | empty, own piece, opposing piece | all three |
| Number of own pieces | count | 0 to 16 | 0, 1, 2 |
| Legal moves from an own piece | count | 0 to many | 0, 1 |
| Location of a movable piece | board boundary | rows and columns 0 through 7 | `(0,0)`, `(7,7)`, interior square |
| Scan progress | sequence | stop at first legal move | first own piece movable, later own piece movable, no piece movable |

The whole-board query is read-only. It never executes a move itself; when backed by `SafeMoves`, candidate moves
are evaluated on board copies. Finding any non-empty destination set is enough, so later squares are not queried.

## Step 4: Test cases

All tests will be in `src/test/java/domain/LegalMovesTest.java`.

### Method under test: `hasAnyFor(Board board, PieceColor color)`

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | empty board; query `WHITE` | `false`; a side with no pieces has no legal move | `hasAnyFor_noOwnPiece_returnsFalse` | :white_check_mark: |
| TC2 | one White piece; `from` returns one destination for it | `true` | `hasAnyFor_oneOwnPieceHasMove_returnsTrue` | :white_check_mark: |
| TC3 | one White piece; `from` returns no destination for it | `false` | `hasAnyFor_ownPieceHasNoMove_returnsFalse` | :white_check_mark: |
| TC4 | empty board; the configured `from` fails if called | `false`, without querying any empty square | `hasAnyFor_emptySquares_doesNotQueryMoves` | :white_check_mark: |
| TC5 | only a Black piece has a destination; query `WHITE` | `false`, and the opposing piece is not passed to `from` | `hasAnyFor_onlyOpponentHasMove_returnsFalse` | :white_check_mark: |
| TC6 | the first White piece has no move and a later White piece has one | `true`; scanning continues past an immobile own piece | `hasAnyFor_laterOwnPieceHasMove_returnsTrue` | :white_check_mark: |
| TC7 | own pieces at `(0,0)` and `(7,7)`; query each color | both colors and both board boundaries are scanned | `hasAnyFor_bothColorsAtBoardEdges_findsMoves` | :white_check_mark: |
| TC8 | the first own piece has a move; a later own-piece query would fail the test | `true` without querying the later piece | `hasAnyFor_firstMoveFound_stopsScanning` | :white_check_mark: |
| TC9 | real `SafeMoves`; en passant is the only available move | `true`, and all 64 squares remain unchanged | `hasAnyFor_onlyEnPassantAvailable_leavesBoardUnchanged` | :white_check_mark: |
| TC10 | real `SafeMoves`; promotion is the only available move | `true`, and all 64 squares remain unchanged | `hasAnyFor_onlyPromotionAvailable_leavesBoardUnchanged` | :white_check_mark: |
| TC11 | `board` or `color` is `null` | `NullPointerException`: "board must not be null" / "color must not be null" | `hasAnyFor_nullArgument_throwsNullPointerException` | :white_check_mark: |
