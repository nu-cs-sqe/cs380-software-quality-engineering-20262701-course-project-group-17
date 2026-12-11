# BVA: `domain.CapturedPieces`

`CapturedPieces` remembers every piece that has been captured, so the game screen can show what each player has taken. Its public methods are `CapturedPieces()`, `add(Piece)` and `getCapturedBy(PieceColor)`.

The behavior comes from the acceptance criteria in issue [#27 feature: capture a piece](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/27). A captured piece always belongs to the other player, so `getCapturedBy(WHITE)` returns the black pieces and `getCapturedBy(BLACK)` returns the white pieces. The class does not need to be told who captured a piece.

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `piece` in `add` | `Piece` reference | any piece; not `null` | a black pawn, a black knight, a white queen, two equal black pawns, `null` |
| `capturer` in `getCapturedBy` | `PieceColor` reference | `WHITE` or `BLACK`; not `null` | `WHITE`, `BLACK`, `null` |
| Captured pieces | collection | 0 to 30 pieces (kings are never captured) | 0, 1, 2 of one color, 3 of both colors |

A null argument throws `NullPointerException` with a message that names the argument. `getCapturedBy` returns an unmodifiable copy, so the caller can't change the record, and a list taken earlier doesn't change after a later capture.

## Step 4: Test cases
All tests are in `src/test/java/domain/CapturedPiecesTest.java`.

### Methods under test: `CapturedPieces()`, `getCapturedBy(PieceColor capturer)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | nothing added | `getCapturedBy(WHITE)` and `getCapturedBy(BLACK)` are empty | `getCapturedBy_nothingAdded_isEmpty` | ✅ |
| TC2 | nothing added; `getCapturedBy(null)` | `NullPointerException`: "capturer must not be null" | `getCapturedBy_nullCapturer_throwsNullPointerException` | ✅ |
| TC3 | a black pawn added; add a white queen to the returned list | `UnsupportedOperationException` | `getCapturedBy_returnedList_cannotBeChanged` | ✅ |
| TC4 | take `getCapturedBy(WHITE)`, then add a black pawn | the list taken earlier is still empty | `getCapturedBy_listTakenEarlier_doesNotChange` | ✅ |

### Method under test: `add(Piece piece)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC5 | add a black pawn | `getCapturedBy(WHITE)` is [black pawn] | `add_blackPiece_countsForWhite` | ✅ |
| TC6 | add a black pawn | `getCapturedBy(BLACK)` is empty | `add_blackPiece_notCountedForBlack` | ✅ |
| TC7 | add a white queen | `getCapturedBy(BLACK)` is [white queen] and `getCapturedBy(WHITE)` is empty | `add_whitePiece_countsForBlack` | ✅ |
| TC8 | add a black pawn, a white queen, then a black knight | `getCapturedBy(WHITE)` is [black pawn, black knight], in capture order | `add_piecesOfBothColors_keepsCaptureOrder` | ✅ |
| TC9 | add two equal black pawns | `getCapturedBy(WHITE)` has 2 pieces | `add_twoEqualPieces_keepsBoth` | ✅ |
| TC10 | `add(null)` | `NullPointerException`: "piece must not be null" | `add_nullPiece_throwsNullPointerException` | ✅ |

### Method under test: `getMaterialAdvantage(PieceColor color)`
Added for the material score, our invented feature ([material-score.md](../requirements/material-score.md)). The advantage is the value of what `color` has captured minus the value of what the opponent has captured. The point values come from [Material.md](Material.md).

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC11 | nothing added | 0 for `WHITE` and 0 for `BLACK` | `getMaterialAdvantage_nothingCaptured_isEven` | :white_check_mark: |
| TC12 | add a black knight | 3 for `WHITE` and -3 for `BLACK` | `getMaterialAdvantage_whiteCapturesKnight_whiteAheadByThree` | :white_check_mark: |
| TC13 | add a black knight, then a white rook | -2 for `WHITE` and 2 for `BLACK` | `getMaterialAdvantage_blackCapturesMore_blackAhead` | :white_check_mark: |
| TC14 | add a black knight, a white rook, then a black pawn and a black pawn | 0 for both: 3 + 1 + 1 against 5 | `getMaterialAdvantage_equalValueCaptured_isEven` | :white_check_mark: |
| TC15 | `getMaterialAdvantage(null)` | `NullPointerException`: "color must not be null" | `getMaterialAdvantage_nullColor_throwsNullPointerException` | :white_check_mark: |
| TC16 | add a promoted white queen | -1 for `WHITE` and 1 for `BLACK`: a promoted pawn counts as a pawn | `getMaterialAdvantage_promotedPieceCaptured_countsAsPawn` | :white_check_mark: |
