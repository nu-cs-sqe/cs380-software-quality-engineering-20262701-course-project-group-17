# BVA: `domain.move.CastlingMoves`

`CastlingMoves` decorates a `LegalMoves` candidate source. It preserves the wrapped destinations and adds a king's castling destination only when the permanent right, home pieces, empty path and king-safety rules all permit it. Querying it is read-only.

## Steps 1-3: Input Analysis

| Input / state | Kind | Values tested |
|---------------|------|---------------|
| `candidates` | reference | a real `PieceMoves` method reference, a controlled candidate set, `null` |
| `board`, `position` | references | castle-ready sparse boards, an empty square, `null` |
| selected piece | partition | king of either color on its home square, king off home, non-king |
| side | enum | kingside, queenside, both available |
| rook state | partition | correct rook, missing, wrong color, wrong type, moved away and returned |
| path occupancy | boundary | each of f/g and b/c/d blocked separately; all empty |
| attacked king path | boundary | current, transit, destination; pawn, knight, slider, enemy king, pinned attacker |
| irrelevant attack | partition | rook square, queenside b-file square |
| observable Board state | collection | all 64 squares, last move, all four rights before and after a query |

Public reference arguments reject `null` with a message naming the argument. An empty source square follows the existing candidate API and throws `IllegalArgumentException("position must hold a piece")`. Returned sets are unmodifiable.

## Step 4: Test Cases

### Execution integration

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC45 | Legal White kingside candidate | destination safety checks the board with king and rook in their final positions | `from_castleReady_checksCompleteDestinationPosition` | ✅ |

### App wiring

`MainView` builds its `Turn` with `new PieceSelection(board)`, whose default rules include `CastlingMoves`. These tests start from the standard position with the squares between the White king and rook emptied, then click through the real `MainView`.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC46 | f1 and g1 empty; click e1, then g1 | king on g1, rook on f1, e1 and h1 empty | `clickSquare_whiteKingsideCastle_movesKingAndRook` | ✅ |
| TC47 | b1, c1 and d1 empty; click e1, then c1 | king on c1, rook on d1, e1 and a1 empty | `clickSquare_whiteQueensideCastle_movesKingAndRook` | ✅ |

| TC48 | f1 and g1 empty; click e1 | g1 (castle) and f1 are highlighted | `clickSquare_kingThatCanCastle_highlightsCastlingSquare` | ✅ |
| TC49 | f1, g1 and f2 empty, Black rook on f3; click e1 | g1 is not highlighted, because the king would pass through check on f1 | `clickSquare_castlingThroughCheck_isNotHighlighted` | ✅ |
| TC50 | f1 and g1 empty; click e1, then g1 | no highlights remain after the castle | `clickSquare_afterCastling_clearsHighlights` | ✅ |

TC46-TC50 are in `src/test/java/ui/MainViewCastlingTest.java`. `MainView` passes `PieceSelection.getHighlights()` to `BoardView.refresh(Set<Position>)`, which colors exactly those squares; `BoardViewTest` checks that highlighted squares get the highlight color and that clearing them restores the normal square colors.

Tests are split by behavior across `CastlingMovesTest`, `CastlingMovesEligibilityTest`, `CastlingMovesPathTest`, `CastlingMovesAttackTest` and `CastlingMovesPurityTest` in `src/test/java/domain/move/`.

### Constructor and candidate preservation

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | a non-king with controlled ordinary destinations | exactly those destinations | `from_nonKing_preservesOrdinaryDestinations` | ✅ |
| TC2 | `candidates` is `null` | `NullPointerException`: "candidates must not be null" | `constructor_nullCandidates_throwsNullPointerException` | ✅ |
| TC3 | `board` is `null` | `NullPointerException`: "board must not be null" | `from_nullBoard_throwsNullPointerException` | ✅ |
| TC4 | `position` is `null` | `NullPointerException`: "position must not be null" | `from_nullPosition_throwsNullPointerException` | ✅ |
| TC5 | source square is empty | `IllegalArgumentException`: "position must hold a piece" | `from_emptySquare_throwsIllegalArgumentException` | ✅ |
| TC6 | a castle-ready king also has ordinary one-square moves | ordinary moves remain and castling is added | `from_castlingReady_retainsOrdinaryKingMoves` | ✅ |
| TC7 | wrapped candidates already contain the castling square | destination occurs once | `from_existingCastleDestination_hasNoDuplicate` | ✅ |
| TC8 | caller tries to add to the returned set | `UnsupportedOperationException` | `from_result_cannotBeChanged` | ✅ |

### Successful sides and piece eligibility

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC9 | White king e1 and rook h1; rights and path clear | includes g1 (7,6) | `from_whiteKingSideReady_addsCastleDestination` | ✅ |
| TC10 | White king e1 and rook a1; rights and path clear | includes c1 (7,2) | `from_whiteQueenSideReady_addsCastleDestination` | ✅ |
| TC11 | Black king e8 and rook h8; rights and path clear | includes g8 (0,6) | `from_blackKingSideReady_addsCastleDestination` | ✅ |
| TC12 | Black king e8 and rook a8; rights and path clear | includes c8 (0,2) | `from_blackQueenSideReady_addsCastleDestination` | ✅ |
| TC13 | both White home rooks and all paths clear | includes c1 and g1 | `from_bothSidesReady_addsBothDestinations` | ✅ |
| TC14 | a non-king is on e1 | no castling destination | `from_nonKingOnHomeSquare_omitsCastles` | ✅ |
| TC15 | White king is off e1 | no castling destination | `from_kingOffHomeSquare_omitsCastles` | ✅ |
| TC16 | Black king is placed on White's e1 | no castling destination | `from_blackKingOnWhiteHome_omitsCastles` | ✅ |
| TC17 | kingside rook is absent | omits g-file destination | `from_missingKingSideRook_omitsCastle` | ✅ |
| TC18 | kingside home square has an opposing rook | omits g-file destination | `from_opponentKingSideRook_omitsCastle` | ✅ |
| TC19 | kingside home square has a same-color non-rook | omits g-file destination | `from_wrongPieceOnRookSquare_omitsCastle` | ✅ |

### Permanent rights

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC20 | king moved away and returned | omits both castling destinations | `from_kingMovedAwayAndBack_omitsBothCastles` | ✅ |
| TC21 | kingside rook moved away and returned | omits kingside only | `from_kingSideRookMovedAwayAndBack_omitsOnlyKingSide` | ✅ |
| TC22 | queenside rook moved away and returned | omits queenside only | `from_queenSideRookMovedAwayAndBack_omitsOnlyQueenSide` | ✅ |
| TC23 | queenside rook moved; kingside otherwise ready | kingside remains available | `from_queenSideRookMoved_keepsKingSide` | ✅ |
| TC24 | kingside rook moved; queenside otherwise ready | queenside remains available | `from_kingSideRookMoved_keepsQueenSide` | ✅ |

### Empty-path boundaries

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC25 | f1 is occupied | omits White kingside | `from_kingSideFFileBlocked_omitsCastle` | ✅ |
| TC26 | g1 is occupied | omits White kingside | `from_kingSideGFileBlocked_omitsCastle` | ✅ |
| TC27 | b1 is occupied | omits White queenside | `from_queenSideBFileBlocked_omitsCastle` | ✅ |
| TC28 | c1 is occupied | omits White queenside | `from_queenSideCFileBlocked_omitsCastle` | ✅ |
| TC29 | d1 is occupied | omits White queenside | `from_queenSideDFileBlocked_omitsCastle` | ✅ |

### Attacked-square boundaries

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC30 | king is currently checked by a sliding piece | omits castling | `from_kingCurrentlyCheckedBySlider_omitsCastle` | ✅ |
| TC31 | kingside transit is attacked by a knight | omits kingside | `from_kingSideTransitAttackedByKnight_omitsCastle` | ✅ |
| TC32 | kingside destination is attacked by a pawn | omits kingside | `from_kingSideDestinationAttackedByPawn_omitsCastle` | ✅ |
| TC33 | queenside transit is attacked | omits queenside | `from_queenSideTransitAttacked_omitsCastle` | ✅ |
| TC34 | queenside destination is attacked | omits queenside | `from_queenSideDestinationAttacked_omitsCastle` | ✅ |
| TC35 | castling rook's square is attacked | castling remains available | `from_rookSquareAttacked_keepsCastle` | ✅ |
| TC36 | queenside b-file square is attacked | queenside remains available | `from_queenSideBFileAttacked_keepsCastle` | ✅ |
| TC37 | transit is attacked by the enemy king | omits castling | `from_transitAttackedByEnemyKing_omitsCastle` | ✅ |
| TC38 | the transit attacker is pinned to its king | omits castling under pseudo-attack semantics | `from_transitAttackerPinned_omitsCastle` | ✅ |

### Query postconditions

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC39 | castle query on a board with a last move and mixed rights | all 64 squares unchanged | `from_castleQuery_leavesEverySquareUnchanged` | ✅ |
| TC40 | same query | last move unchanged | `from_castleQuery_leavesLastMoveUnchanged` | ✅ |
| TC41 | same query | all four rights unchanged | `from_castleQuery_leavesRightsUnchanged` | ✅ |

### Independent input validation

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC42 | permissive candidates; `board` is `null` | `NullPointerException`: "board must not be null" | `from_nullBoardWithPermissiveCandidates_throwsNullPointerException` | ✅ |
| TC43 | permissive candidates; `position` is `null` | `NullPointerException`: "position must not be null" | `from_nullPositionWithPermissiveCandidates_throwsNullPointerException` | ✅ |
| TC44 | permissive candidates; source square is empty | `IllegalArgumentException`: "position must hold a piece" | `from_emptySourceWithPermissiveCandidates_throwsIllegalArgumentException` | ✅ |
