# BVA: `domain.GameResult`

`GameResult` is the immutable result of a finished game. Its public methods are `GameResult.win(PieceColor, EndReason)`, `GameResult.draw(EndReason)`, `getWinner()` and `getReason()`.

The behavior comes from the acceptance criteria in issue [#28 feature: resign or agree to a draw](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/28). A resignation is a win for the opponent, and an accepted draw has no winner, so `getWinner()` returns `Optional.empty()` for a draw.

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `winner` in `win` | `PieceColor` reference | `WHITE` or `BLACK`; not `null` | `WHITE`, `BLACK`, `null` |
| `reason` in `win` | `EndReason` reference | any reason; not `null` | `RESIGNATION`, `null` |
| `reason` in `draw` | `EndReason` reference | any reason; not `null` | `AGREEMENT`, `null` |

A null argument throws `NullPointerException` with a message that names the argument. `EndReason` is an enum, so it has no BVA file of its own.

## Step 4: Test cases
All tests are in `src/test/java/domain/GameResultTest.java`.

### Methods under test: `win(PieceColor winner, EndReason reason)`, `getWinner()`, `getReason()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | `win(BLACK, RESIGNATION)` | `getWinner()` is `Optional.of(BLACK)` | `win_black_hasBlackWinner` | ✅ |
| TC2 | `win(WHITE, RESIGNATION)` | `getWinner()` is `Optional.of(WHITE)` | `win_white_hasWhiteWinner` | ✅ |
| TC3 | `win(BLACK, RESIGNATION)` | `getReason()` is `RESIGNATION` | `win_resignation_hasResignationReason` | ✅ |
| TC4 | `win(null, RESIGNATION)` | `NullPointerException`: "winner must not be null" | `win_nullWinner_throwsNullPointerException` | ✅ |
| TC5 | `win(WHITE, null)` | `NullPointerException`: "reason must not be null" | `win_nullReason_throwsNullPointerException` | ✅ |

### Methods under test: `draw(EndReason reason)`, `getWinner()`, `getReason()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC6 | `draw(AGREEMENT)` | `getWinner()` is `Optional.empty()` | `draw_agreement_hasNoWinner` | ✅ |
| TC7 | `draw(AGREEMENT)` | `getReason()` is `AGREEMENT` | `draw_agreement_hasAgreementReason` | ✅ |
| TC8 | `draw(null)` | `NullPointerException`: "reason must not be null" | `draw_nullReason_throwsNullPointerException` | ✅ |
