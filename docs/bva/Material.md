# BVA: `domain.Material`

`Material` gives the point value of each piece type, for the material score (our invented feature). Its one public method is `valueOf(PieceType)`.

The behavior comes from [docs/requirements/material-score.md](../requirements/material-score.md).

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `type` in `valueOf` | `PieceType` (enum) | one of the 6 piece types; not `null` | all 6 types, `null` |

`PieceType` has exactly six values, so every one is tested. Knight and bishop share a value, so each is checked on its own. A null argument throws `NullPointerException` with a message that names the argument.

## Step 4: Test cases
All tests will be in `src/test/java/domain/MaterialTest.java`.

### Method under test: `valueOf(PieceType type)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | `PAWN` | 1 | `valueOf_pawn_isOne` | :white_check_mark: |
| TC2 | `KNIGHT` and `BISHOP` | 3 each | `valueOf_minorPieces_areThree` | :white_check_mark: |
| TC3 | `ROOK` | 5 | `valueOf_rook_isFive` | :white_check_mark: |
| TC4 | `QUEEN` | 9 | `valueOf_queen_isNine` | :white_check_mark: |
| TC5 | `KING` | 0 | `valueOf_king_isZero` | :white_check_mark: |
| TC6 | `null` | `NullPointerException`: "type must not be null" | `valueOf_nullType_throwsNullPointerException` | :white_check_mark: |
