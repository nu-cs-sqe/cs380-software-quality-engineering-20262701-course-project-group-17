# BVA: `domain.SafeMoves`

## Castling simulation

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| Castle-1 | Controlled candidate g1 for a castle-ready White king | simulation copy has king and rook in final positions, original board stays unchanged | `from_castleCandidate_simulatesKingAndRookOnCopy` | :x: |

`SafeMoves` finishes the move-legality part of issue
[#48 feature: detect check](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48).
It also covers "a king can't move to a square attacked by the opponent" from
[#22](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/22).
The requirements are in [check-detection.md](../requirements/check-detection.md), under
"Reject a Move That Leaves the King in Check".

`SafeMoves` implements `LegalMoves`, so it plugs into `PieceSelection` the same way `PieceMoves` does:

```java
new PieceSelection(board, new SafeMoves(new PieceMoves()::from))
```

Its public members are the constructor `SafeMoves(LegalMoves candidates)` and
`Set<Position> from(Board board, Position position)`. `from` asks `candidates` where the piece could go,
tries each move on a copy of the board, and keeps only the moves after which the mover's own king is not in
check (using `CheckDetector`). The board passed in is never changed.

## Steps 1-3: Input analysis
| Input / State | Kind | Valid range | Values tested |
|---------------|------|-------------|---------------|
| `candidates` | reference | non-`null` | `new PieceMoves()::from`, `null` |
| `board` | reference | non-`null`, holds exactly one king of the mover's color | standard board, partial boards, `null` |
| `position` | reference | holds a piece | a white pawn, a pinned rook (both colors), a king, a bishop, a knight, an empty square, `null` |
| Mover's color | enum | `WHITE`, `BLACK` | both |
| What a candidate move does to the king | partition | leaves it safe, or leaves it attacked | safe, exposes a pin line, walks the king into an attack, fails to answer a check, captures a protected or unprotected checker |
| Number of moves removed | count | 0 to all | none (standard opening), some (pin, king next to a rook), all but one or two (in check) |
| Board after `from` | state | unchanged | all 64 squares compared before and after |

The interesting boundary is between a move that keeps the king safe and one that leaves it attacked. Each
case below puts the two side by side on one board: the moves that survive and the moves that are removed.
A pinned piece is tested for both colors, because the filter must use the moving piece's own color.

## Step 4: Test cases
All tests are in `src/test/java/domain/SafeMovesTest.java`. Coordinates follow
[game-rules.md](../requirements/game-rules.md): row 0 is Black's back rank, row 7 is White's.

### Constructor: `SafeMoves(LegalMoves candidates)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | `candidates` is `null` | `NullPointerException`: "candidates must not be null" | `constructor_nullCandidates_throwsNullPointerException` | ✅ |

### Method under test: `from(Board board, Position position)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC2 | standard board; the white pawn on (6,4) | {(5,4), (4,4)}; nothing is removed when the king is safe | `from_kingNotThreatened_keepsEveryCandidate` | ✅ |
| TC3 | white king (7,4), white rook (6,4), black rook (0,4) pinning it | {(5,4), (4,4), (3,4), (2,4), (1,4), (0,4)}; the rook stays on the file and can capture the pinner, but can't step sideways | `from_pinnedWhiteRook_staysOnPinLine` | ✅ |
| TC4 | black king (0,4), black rook (1,4), white queen (7,4) pinning it | {(2,4), (3,4), (4,4), (5,4), (6,4), (7,4)}; the filter uses the black king for a black piece | `from_pinnedBlackRook_staysOnPinLine` | ✅ |
| TC5 | white king (7,4), black rook (0,3) | {(6,4), (6,5), (7,5)}; the king can't step onto the attacked file (7,3) or (6,3) | `from_kingBesideAttackedFile_cannotStepIntoCheck` | ✅ |
| TC6 | white king (7,0) checked by a black rook (0,0); white knight (2,1) | {(0,0), (4,0)}; in check, the knight can only capture the checker or block the line | `from_inCheck_onlyCaptureOrBlockRemains` | ✅ |
| TC7 | white king (7,4) checked by a black queen (6,5), which a black rook (0,5) protects | {(7,3)}; the king can't capture a protected checker | `from_checkerIsProtected_kingCannotCaptureIt` | ✅ |
| TC8 | white king (7,4) checked by an unprotected black queen (6,5) | {(7,3), (6,5)}; the king can capture an unprotected checker | `from_checkerIsUnprotected_kingCanCaptureIt` | ✅ |
| TC9 | the board from TC3; snapshot all 64 squares, then call `from` on (6,4) | every square holds the same piece afterward | `from_anyPosition_leavesBoardUnchanged` | ✅ |
| TC10 | standard board; empty square (4,4) | `IllegalArgumentException`: "position must hold a piece" | `from_emptySquare_throwsIllegalArgumentException` | ✅ |
| TC11 | `board` is `null`, or `position` is `null` | `NullPointerException`: "board must not be null" / "position must not be null" | `from_nullArgument_throwsNullPointerException` | ✅ |

### En passant and check (issue #23)
`SafeMoves` tries each move with `MoveExecutor`, so an en passant capture is checked with the captured pawn removed. The tests are in `src/test/java/domain/SafeMovesTest.java`.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC12 | white king (3,0), white pawn (3,4), black rook (3,7); black pawn just moved (1,3) to (3,3) | {(2,4)}; en passant would take both pawns off row 3 and leave the king facing the rook | `from_enPassantExposesKing_isRemoved` | ✅ |
| TC13 | the same, without the black rook | {(2,4), (2,3)} | `from_enPassantKeepsKingSafe_isKept` | ✅ |
