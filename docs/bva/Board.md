# BVA: `domain.Board`

`Board` owns the 8×8 grid and permanent castling history. Its public methods come from the design in [design/README.md](../design/README.md): `Board()`, `Board.createStandard()`, `getPiece(Position)`, `isEmpty(Position)`, `placePiece(Position, Piece)`, `movePiece(Position, Position)`, `removePiece(Position)`, `copy()`, `getLastMove()` and `hasCastlingRight(PieceColor, CastlingSide)`. `movePiece` was added for issue [#26 feature: move a piece and switch turns](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/26), and issue [#27 feature: capture a piece](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/27) made it capture: it returns the piece that was on `to`.

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `position` in `getPiece`, `isEmpty`, `placePiece` | `Position` reference | any on-board square, or `null` | the four corners (0,0), (0,7), (7,0), (7,7); an inner square (3,4) and its four neighbours; a separate but equal `Position`; `null` |
| `from`, `to` in `movePiece` | `Position` references | `from` holds a piece, `to` is a different square; not `null` | an inner square and its neighbour, the opposite corners (0,7) and (7,0), an empty `from`, `from` equal to `to`, `null` |
| Piece on `to` in `movePiece` | optional state | empty, or an opponent's piece | empty, an opponent's piece, a piece of the same color (white and black) |
| `piece` in `placePiece` | `Piece` reference | any piece, or `null` | a white king, a black queen, `null` |
| Square state | collection (empty / occupied) | empty or holding one piece | empty, occupied, occupied and then replaced |
| Board returned by `createStandard()` | collection (64 squares) | the FIDE starting position | every row 0 to 7, including both edges of the empty middle (rows 2 and 5) and both pawn rows (1 and 6) |

Why there are no off-board cases here: `Position` rejects any row or col outside 0 to 7 in its constructor (see [Position.md](Position.md), TC3 to TC6). So `Board` can never receive an off-board square, and its boundaries are the corners of the grid. Testing (0,7) and (7,0) separately also catches a row/col swap in the grid indexing.

Null handling: following *Clean Code* Ch. 7 ("Don't pass null"), every public method rejects a `null` argument with `Objects.requireNonNull`, which throws a `NullPointerException` whose message names the argument. `getPiece` never returns `null`; it returns `Optional.empty()` for an empty square.

Placing a piece on an occupied square replaces the old piece. Move legality belongs to the movement rules, not to `Board`.

`movePiece` only moves what is there. It throws `IllegalArgumentException` when `from` is empty or equal to `to`, because both would lose or invent a piece. It also throws `IllegalArgumentException` when `to` holds a piece of the same color, because a piece can never capture its own side. When `to` holds an opponent's piece, that piece is captured: it leaves the board and `movePiece` returns it. When `to` is empty, `movePiece` returns `Optional.empty()`. Whether the move is legal is checked before it is called (see [Turn.md](Turn.md)).

## Step 4: Test cases
Tests are split across `BoardTest`, `BoardMovePieceTest`, `BoardLastMoveTest`, `BoardCopyTest`,
`BoardCastlingRightsTest` and `BoardCastlingPlacementTest` in `src/test/java/domain/`.

### Method under test: `Board()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | a new empty board; check all 64 squares from (0,0) to (7,7) | `isEmpty` is `true` for every square | `constructor_newBoard_allSquaresAreEmpty` | ✅ |
| TC2 | a new empty board; check all 64 squares from (0,0) to (7,7) | `getPiece` returns `Optional.empty()` for every square | `constructor_newBoard_getPieceReturnsEmptyForAllSquares` | ✅ |

### Method under test: `placePiece(Position position, Piece piece)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC3 | empty board; place a white king on (0,0) (lower corner) | `getPiece((0,0))` contains a white king | `placePiece_lowerCorner_pieceIsStored` | ✅ |
| TC4 | empty board; place a white king on (7,7) (upper corner) | `getPiece((7,7))` contains a white king | `placePiece_upperCorner_pieceIsStored` | ✅ |
| TC5 | empty board; place a white king on (0,7) | `getPiece((0,7))` contains a white king, and `isEmpty((7,0))` is `true` | `placePiece_rowZeroColSeven_doesNotSwapRowAndCol` | ✅ |
| TC6 | empty board; place a white king on (7,0) | `getPiece((7,0))` contains a white king, and `isEmpty((0,7))` is `true` | `placePiece_rowSevenColZero_doesNotSwapRowAndCol` | ✅ |
| TC7 | empty board; place a white king on (3,4) | (3,4) holds the white king; neighbours (2,4), (4,4), (3,3), (3,5) are all empty | `placePiece_innerSquare_onlyThatSquareChanges` | ✅ |
| TC8 | (3,4) holds a white king; place a black queen on (3,4) | `getPiece((3,4))` contains a black queen | `placePiece_occupiedSquare_replacesPiece` | ✅ |
| TC9 | empty board; place a white king using one `new Position(3,4)`, then read with a separate `new Position(3,4)` | `getPiece` contains a white king | `placePiece_separateEqualPosition_findsPiece` | ✅ |
| TC10 | empty board; `placePiece(null, white king)` | `NullPointerException`: "position must not be null" | `placePiece_nullPosition_throwsNullPointerException` | ✅ |
| TC11 | empty board; `placePiece((3,4), null)` | `NullPointerException`: "piece must not be null" | `placePiece_nullPiece_throwsNullPointerException` | ✅ |

### Method under test: `getPiece(Position position)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC12 | (3,4) holds a white king; read (3,4) | `Optional` containing a piece with type KING and color WHITE | `getPiece_occupiedSquare_returnsPiece` | ✅ |
| TC13 | (3,4) holds a white king; read the neighbour (3,5) | `Optional.empty()` | `getPiece_emptySquare_returnsEmptyOptional` | ✅ |
| TC14 | empty board; `getPiece(null)` | `NullPointerException`: "position must not be null" | `getPiece_nullPosition_throwsNullPointerException` | ✅ |

### Method under test: `isEmpty(Position position)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC15 | (3,4) holds a white king; check the neighbour (3,5) | `true` | `isEmpty_emptySquare_returnsTrue` | ✅ |
| TC16 | (3,4) holds a white king; check (3,4) | `false` | `isEmpty_occupiedSquare_returnsFalse` | ✅ |
| TC17 | empty board; `isEmpty(null)` | `NullPointerException`: "position must not be null" | `isEmpty_nullPosition_throwsNullPointerException` | ✅ |

### Method under test: `createStandard()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC18 | standard board; read row 0, cols 0 to 7 | black Rook, Knight, Bishop, Queen, King, Bishop, Knight, Rook (black queen on (0,3), black king on (0,4)) | `createStandard_rowZero_hasBlackBackRank` | ✅ |
| TC19 | standard board; read row 1, cols 0 to 7 | 8 black pawns | `createStandard_rowOne_hasBlackPawns` | ✅ |
| TC20 | standard board; read rows 2 to 5 (edges: row 2 and row 5), cols 0 to 7 | all 32 squares are empty | `createStandard_rowsTwoToFive_areEmpty` | ✅ |
| TC21 | standard board; read row 6, cols 0 to 7 | 8 white pawns | `createStandard_rowSix_hasWhitePawns` | ✅ |
| TC22 | standard board; read row 7, cols 0 to 7 | white Rook, Knight, Bishop, Queen, King, Bishop, Knight, Rook (white queen on (7,3), white king on (7,4)) | `createStandard_rowSeven_hasWhiteBackRank` | ✅ |
| TC23 | standard board; count pieces by color and type over all 64 squares | 32 pieces in total; each color has 8 pawns, 2 rooks, 2 knights, 2 bishops, 1 queen, 1 king | `createStandard_allSquares_hasSixteenPiecesPerColor` | ✅ |
| TC24 | call `createStandard()` twice; place a white king on (4,4) of the first board | (4,4) on the second board is still empty | `createStandard_calledTwice_returnsIndependentBoards` | ✅ |

### Method under test: `movePiece(Position from, Position to)`
These tests are in `src/test/java/domain/BoardMovePieceTest.java`, which keeps `BoardTest.java` under the 400-line limit.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC25 | (3,4) holds a white king; move (3,4) to (3,5) | (3,5) holds the white king and (3,4) is empty | `movePiece_toNeighbour_movesPieceAndEmptiesFrom` | ✅ |
| TC26 | (0,7) holds a black queen; move (0,7) to (7,0) | (7,0) holds the black queen and (0,7) is empty | `movePiece_oppositeCorners_doesNotSwapRowAndCol` | ✅ |
| TC27 | empty board; move (3,4) to (3,5) | `IllegalArgumentException`: "from must hold a piece" | `movePiece_emptyFrom_throwsIllegalArgumentException` | ✅ |
| TC28 | (3,4) holds a white king; move (3,4) to (3,4) | `IllegalArgumentException`: "from and to must be different"; (3,4) still holds the white king | `movePiece_sameFromAndTo_throwsIllegalArgumentException` | ✅ |
| TC29 | empty board; `movePiece(null, (3,5))` | `NullPointerException`: "from must not be null" | `movePiece_nullFrom_throwsNullPointerException` | ✅ |
| TC30 | (3,4) holds a white king; `movePiece((3,4), null)` | `NullPointerException`: "to must not be null" | `movePiece_nullTo_throwsNullPointerException` | ✅ |
| TC31 | (3,4) holds a white king and (3,5) a black queen; move (3,4) to (3,5) | (3,5) holds the white king, (3,4) is empty and the result is `Optional.of(black queen)` | `movePiece_ontoOpponentPiece_capturesIt` | ✅ |
| TC32 | (3,4) holds a white king; move (3,4) to the empty (3,5) | the result is `Optional.empty()` | `movePiece_toEmptySquare_capturesNothing` | ✅ |
| TC33 | (3,4) holds a white king and (3,5) a white queen; move (3,4) to (3,5) | `IllegalArgumentException`: "to must not hold a piece of the same color"; (3,4) still holds the white king and (3,5) the white queen | `movePiece_ontoWhitePiece_throwsIllegalArgumentException` | ✅ |
| TC34 | (0,0) holds a black rook and (0,1) a black knight; move (0,0) to (0,1) | `IllegalArgumentException`: "to must not hold a piece of the same color"; both pieces stay | `movePiece_ontoBlackPiece_throwsIllegalArgumentException` | ✅ |
| TC35 | (0,0) holds a black rook and (7,7) a white rook; move (0,0) to (7,7) | (7,7) holds the black rook, (0,0) is empty and the result is `Optional.of(white rook)` | `movePiece_blackCapturesInCorner_capturesWhitePiece` | ✅ |

TC31 to TC35 come from #27: a capture removes the opponent's piece and the moving piece takes its square (TC31, TC35), and a piece can never move onto its own color (TC33, TC34).

### Method under test: `copy()`
`copy()` was added for the rest of issue [#48 feature: detect check](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48). `SafeMoves` tries each move on a copy, so the real board never changes while it checks. The tests are in `src/test/java/domain/BoardCopyTest.java`.

| Input | Kind | Values tested |
|-------|------|---------------|
| Board being copied | collection (64 squares) | the standard position (all four corners and both empty middle edges are covered by comparing every square) |
| Later change | which board changes after the copy | the copy, the original |

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC36 | standard board; `copy()` | every one of the 64 squares of the copy holds the same piece as the original, or is empty when the original is | `copy_standardBoard_hasSamePieceOnEverySquare` | ✅ |
| TC37 | standard board and its copy; move (6,4) to (4,4) on the copy | the original still has the white pawn on (6,4) and (4,4) is empty | `copy_moveOnCopy_leavesOriginalUnchanged` | ✅ |
| TC38 | standard board and its copy; move (6,4) to (4,4) on the original | the copy still has the white pawn on (6,4) and (4,4) is empty | `copy_moveOnOriginal_leavesCopyUnchanged` | ✅ |

### Methods under test: `getLastMove()` and `removePiece(Position position)`
These were added for issues [#23](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/23) and [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/24); see [special-moves-in-play.md](../requirements/special-moves-in-play.md). En passant depends on the move just made, so the board remembers it. `removePiece` takes the pawn captured en passant off its own square. The tests are in `src/test/java/domain/BoardLastMoveTest.java`.

| Input | Kind | Values tested |
|-------|------|---------------|
| Moves made so far | count | 0, 1, 2, and a move that was rejected |
| `position` in `removePiece` | `Position` reference | an occupied square, an empty square, `null` |

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC39 | standard board, no moves | `getLastMove()` is empty | `getLastMove_noMoves_isEmpty` | ✅ |
| TC40 | standard board; move (6,4) to (4,4) | the last move is from (6,4) to (4,4) | `getLastMove_afterOneMove_returnsIt` | ✅ |
| TC41 | standard board; move (6,4) to (4,4), then (1,3) to (3,3) | the last move is from (1,3) to (3,3) | `getLastMove_afterTwoMoves_returnsTheSecond` | ✅ |
| TC42 | standard board; move (6,4) to (4,4), then try (7,0) onto the white pawn on (6,0) | `IllegalArgumentException`, and the last move is still from (6,4) to (4,4) | `getLastMove_rejectedMove_keepsPreviousMove` | ✅ |
| TC43 | standard board; move (6,4) to (4,4), then `copy()` | the copy's last move is from (6,4) to (4,4) | `copy_afterMove_keepsLastMove` | ✅ |
| TC44 | standard board; `removePiece((6,4))` | returns the white pawn, and (6,4) is empty | `removePiece_occupiedSquare_returnsAndRemovesPiece` | ✅ |
| TC45 | standard board; `removePiece((4,4))` | returns `Optional.empty()`, and the board still has 32 pieces | `removePiece_emptySquare_returnsEmpty` | ✅ |
| TC46 | `removePiece(null)` | `NullPointerException`: "position must not be null" | `removePiece_nullPosition_throwsNullPointerException` | ✅ |

### Method under test: `hasCastlingRight(PieceColor color, CastlingSide side)` and rights history

Issue [#51](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51) adds four independent, permanent history values. A new board has each historical right, but an actual castle additionally requires the correct home king/rook, clear path and safe king path; those rules are covered in [CastlingMoves.md](CastlingMoves.md).

| Input / state | Kind | Values tested |
|---------------|------|---------------|
| `color` | enum reference | White, Black, `null` |
| `side` | enum reference | kingside, queenside, `null` |
| successful move | partition | either king, each of four home rooks, non-home rook, unrelated pawn |
| lost home rook | partition | captured and removed, both colors and sides |
| move outcome | partition | accepted, rejected before mutation |
| board ownership | partition | original, copy; later mutation of either one |

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC47 | new board; White kingside | `true` | `hasCastlingRight_newBoardWhiteKingSide_returnsTrue` | ✅ |
| TC48 | new board; White queenside | `true` | `hasCastlingRight_newBoardWhiteQueenSide_returnsTrue` | ✅ |
| TC49 | new board; Black kingside | `true` | `hasCastlingRight_newBoardBlackKingSide_returnsTrue` | ✅ |
| TC50 | new board; Black queenside | `true` | `hasCastlingRight_newBoardBlackQueenSide_returnsTrue` | ✅ |
| TC51 | `color` is `null` | `NullPointerException`: "color must not be null" | `hasCastlingRight_nullColor_throwsNullPointerException` | ✅ |
| TC52 | `side` is `null` | `NullPointerException`: "side must not be null" | `hasCastlingRight_nullSide_throwsNullPointerException` | ✅ |
| TC53 | White king moves away and back | both White rights permanently false | `movePiece_whiteKingAwayAndBack_revokesBothRights` | ✅ |
| TC54 | Black king moves away and back | both Black rights permanently false | `movePiece_blackKingAwayAndBack_revokesBothRights` | ✅ |
| TC55 | White h1 rook moves away and back | White kingside false; queenside true | `movePiece_whiteKingRookAwayAndBack_revokesOnlyKingSide` | ✅ |
| TC56 | White a1 rook moves away and back | White queenside false; kingside true | `movePiece_whiteQueenRookAwayAndBack_revokesOnlyQueenSide` | ✅ |
| TC57 | Black h8 rook moves away and back | Black kingside false; queenside true | `movePiece_blackKingRookAwayAndBack_revokesOnlyKingSide` | ✅ |
| TC58 | Black a8 rook moves away and back | Black queenside false; kingside true | `movePiece_blackQueenRookAwayAndBack_revokesOnlyQueenSide` | ✅ |
| TC59 | unrelated White pawn move | both White rights remain true | `movePiece_unrelatedWhitePawn_keepsWhiteRights` | ✅ |
| TC60 | unrelated Black pawn move | both Black rights remain true | `movePiece_unrelatedBlackPawn_keepsBlackRights` | ✅ |
| TC61 | White h1 rook is captured | White kingside false; queenside true | `movePiece_capturesWhiteKingRook_revokesKingSide` | ✅ |
| TC62 | White a1 rook is captured | White queenside false; kingside true | `movePiece_capturesWhiteQueenRook_revokesQueenSide` | ✅ |
| TC63 | Black h8 rook is captured | Black kingside false; queenside true | `movePiece_capturesBlackKingRook_revokesKingSide` | ✅ |
| TC64 | Black a8 rook is captured | Black queenside false; kingside true | `movePiece_capturesBlackQueenRook_revokesQueenSide` | ✅ |
| TC65 | another rook is placed on a captured rook's home square | the lost right stays false | `placePiece_afterHomeRookCapture_doesNotRestoreRight` | ✅ |
| TC66 | remove White h1 rook | White kingside false; queenside true | `removePiece_whiteKingRook_revokesKingSide` | ✅ |
| TC67 | remove White a1 rook | White queenside false; kingside true | `removePiece_whiteQueenRook_revokesQueenSide` | ✅ |
| TC68 | remove Black h8 rook | Black kingside false; queenside true | `removePiece_blackKingRook_revokesKingSide` | ✅ |
| TC69 | remove Black a8 rook | Black queenside false; kingside true | `removePiece_blackQueenRook_revokesQueenSide` | ✅ |
| TC70 | remove an empty rook home square | all rights remain true | `removePiece_emptyHomeSquare_keepsRights` | ✅ |
| TC71 | remove a home king | both rights for that color become false | `removePiece_homeKing_revokesBothRights` | ✅ |
| TC72 | a king move onto a same-color piece is rejected | all rights and the prior last move remain unchanged | `movePiece_rejectedKingMove_keepsRights` | ✅ |
| TC73 | copy a board with mixed rights | copy has the same four values | `copy_mixedCastlingRights_keepsAllRights` | ✅ |
| TC74 | revoke a right on the copy | original rights remain unchanged | `copy_moveOnCopy_leavesOriginalRightsUnchanged` | ✅ |
| TC75 | revoke a right on the original | copy rights remain unchanged | `copy_moveOnOriginal_leavesCopyRightsUnchanged` | ✅ |
| TC76 | move a rook that did not start on its own home square | all rights remain true | `movePiece_offHomeRook_keepsRights` | ✅ |
| TC77 | remove a wrong-color rook from another color's home square | rights for both colors remain true | `removePiece_wrongColorHomeRook_keepsRights` | ✅ |
| TC78 | remove a home rook, then place another rook there | the lost right stays false | `placePiece_afterHomeRookRemoval_doesNotRestoreRight` | ✅ |
| TC79 | replace White's h1 rook through `placePiece` | White kingside false; queenside true | `placePiece_overwritesHomeRook_revokesRight` | ✅ |
| TC80 | replace a home rook, then place another rook there | the lost right stays false | `placePiece_afterHomeRookOverwrite_doesNotRestoreRight` | ✅ |
| TC81 | replace White's e1 king through `placePiece` | both White rights become false | `placePiece_overwritesHomeKing_revokesBothRights` | ✅ |
| TC82 | replace a home king, then place a king there | both lost rights stay false | `placePiece_afterHomeKingOverwrite_doesNotRestoreRights` | ✅ |
