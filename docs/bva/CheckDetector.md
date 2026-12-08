# BVA: `domain.CheckDetector`

`CheckDetector` covers the check-detection part of issue
[#48](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48).
The requirements are in
[check-detection.md](../requirements/check-detection.md).

Its public method is
`boolean isInCheck(Board board, PieceColor kingColor)`.
It answers whether the king of `kingColor` is attacked in the supplied board
state. It does not filter legal moves or modify the board.

The board must contain exactly one king of `kingColor`. Partial boards are
otherwise valid, so tests may omit pieces unrelated to the attack being
examined.

Each test case below maps to exactly one ordinary `@Test`. Where a rule has
two sides of the same boundary, such as a clear line and a blocked line, both
sides are checked by that one test.

## Steps 1-3: Input analysis

| Input / State                  | Kind                                         | Valid range                    | Values tested                              |
|--------------------------------|----------------------------------------------|--------------------------------|--------------------------------------------|
| `board`                        | reference                                    | non-`null`                     | partial boards, `null`                     |
| `kingColor`                    | enum reference                               | `WHITE` or `BLACK`; non-`null` | `WHITE`, `BLACK`, `null`                   |
| Number of kings of `kingColor` | discrete count                               | exactly 1                      | 0, 1, 2                                    |
| Candidate piece color          | enum relationship                            | opposing or friendly           | both relationships                         |
| Opposing piece type            | enum                                         | all six chess piece types      | pawn, knight, bishop, rook, queen, king    |
| Attack result                  | boolean partition                            | attacked or not attacked       | both                                       |
| Pawn relationship to king      | geometric partition                          | diagonal attack only           | diagonal for both colors, directly forward |
| Sliding path                   | sequence ending at the first occupied square | clear or blocked               | clear, blocked by either color             |
| Attacker legality              | attack pattern                               | pins do not remove attacks     | unpinned and pinned attackers              |
| Board position                 | row and column interval 0 to 7               | any on-board square            | corners `(0,0)` and `(7,7)`, edges, center |
| Board mutation                 | before/after state                           | unchanged                      | all 64 squares compared before and after   |

The method evaluates attack patterns rather than the attacker's fully legal
moves. Therefore, a pinned piece still attacks the king. A pawn attacks
diagonally, not directly forward. A sliding attack ends at the first occupied
square regardless of that piece's color.

## Step 4: Test cases

All tests will be in `src/test/java/domain/CheckDetectorTest.java`.

### Method under test: `isInCheck(Board board, PieceColor kingColor)`

| ID   | State / Input                                                                                                                                                                                                                                     | Expected output                                                                                        | Test method                                                              | Implemented? |
|------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------|--------------|
| TC1  | White king on `(4,4)` and White knight on `(2,3)`; evaluate `WHITE`                                                                                                                                                                               | `false`; a friendly piece does not check its own king                                                  | `isInCheck_onlyFriendlyPieceAttacksKing_returnsFalse`                    | :white_check_mark: |
| TC2  | Evaluate `WHITE` on three boards: (a) White king `(0,0)`, Black rook `(0,7)`, and a non-attacking Black knight `(7,6)`; (b) the same rook line with a Black knight blocking on `(0,4)`; (c) the same line with a White knight blocking on `(0,4)` | (a) `true`; (b) and (c) `false`; the first occupied square blocks the rook regardless of color         | `isInCheck_rookLineClearOrBlocked_stopsAtFirstOccupiedSquare`            | :white_check_mark: |
| TC3  | Black king on `(0,0)` and White bishop on `(7,7)` with a clear diagonal; evaluate `BLACK`                                                                                                                                                         | `true`                                                                                                 | `isInCheck_enemyBishopConnectsOppositeCorners_returnsTrue`               | :white_check_mark: |
| TC4  | White king on `(3,7)` and Black queen on `(3,0)`; snapshot all 64 squares before evaluating `WHITE`                                                                                                                                               | returns `true`, and every square contains the same piece afterward                                     | `isInCheck_enemyQueenAttacksKing_reportsCheckWithoutChangingBoard`       | :white_check_mark: |
| TC5  | White king on `(3,4)`; Black knight on `(1,3)` attacks it but is pinned to the Black king on `(0,3)` by a White rook on `(7,3)`; evaluate `WHITE`                                                                                                 | `true`; the pinned knight still attacks                                                                | `isInCheck_enemyKnightPinnedToOwnKing_returnsTrue`                       | :white_check_mark: |
| TC6  | Evaluate three pawn positions: (a) White king `(4,4)`, Black pawn `(3,3)`; (b) Black king `(3,5)`, White pawn `(4,4)`; (c) White king `(4,4)`, Black pawn directly ahead on `(3,4)`                                                               | (a) and (b) `true`; (c) `false`; pawns attack diagonally forward for both colors, not directly forward | `isInCheck_pawnPositions_useForwardDiagonalAttackPattern`                | :white_check_mark: |
| TC7  | White king on `(4,4)` and Black king on adjacent square `(3,3)`; evaluate `WHITE`                                                                                                                                                                 | `true`                                                                                                 | `isInCheck_enemyKingIsAdjacent_returnsTrue`                              | :white_check_mark: |
| TC8  | `board` is `null`; `kingColor` is `WHITE`                                                                                                                                                                                                         | `NullPointerException`: `"board must not be null"`                                                     | `isInCheck_nullBoard_throwsNullPointerException`                         | :white_check_mark: |
| TC9  | Board contains one White king; `kingColor` is `null`                                                                                                                                                                                              | `NullPointerException`: `"kingColor must not be null"`                                                 | `isInCheck_nullKingColor_throwsNullPointerException`                     | :white_check_mark: |
| TC10 | Board contains no White king; evaluate `WHITE`                                                                                                                                                                                                    | `IllegalArgumentException`: `"board must contain exactly one WHITE king"`                              | `isInCheck_noKingOfRequestedColor_throwsIllegalArgumentException`        | :white_check_mark: |
| TC11 | Board contains two White kings; evaluate `WHITE`                                                                                                                                                                                                  | `IllegalArgumentException`: `"board must contain exactly one WHITE king"`                              | `isInCheck_multipleKingsOfRequestedColor_throwsIllegalArgumentException` | :white_check_mark: |
