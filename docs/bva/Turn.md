# BVA: `domain.Turn`

## Castling integration

The controlled endgame fixture suppresses the receiving side's ordinary candidates to isolate castling. On a real board, lawful castling also permits the one-square king move to the safe transit square.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC64 | Standard board, both players develop knight and bishop | default pipeline offers and executes kingside castles for both colors | `click_standardOpening_castlesWithDefaultRules` | ✅ |
| TC65 | Both colors have their queenside home pieces and clear paths | each color can castle queenside | `click_clearQueenside_castlesForEitherColor` | ✅ |
| TC66 | White executes a castle | Black moves next | `click_castle_passesTurnOnce` | ✅ |
| TC67 | White castle followed by returning White's king and rook to their home squares | selection omits both castle destinations after the earlier castle | `click_afterCastleAndReturn_cannotCastleAgain` | ✅ |
| TC68 | Controlled ordinary candidates, Black's only remaining pipeline candidate is g8 | `hasAnyFor` returns true, Turn stays active and g8 is highlighted | `click_onlyCastleCandidate_doesNotEndGame` | ✅ |
| TC69 | Controlled ordinary candidates, e8 is in check | castling is excluded and scan reports checkmate | `click_checkedCastleCandidate_endsInCheckmate` | ✅ |
| TC70 | Controlled ordinary candidates, f8 is attacked | castling is excluded and scan reports stalemate | `click_attackedCastleTransit_endsInStalemate` | ✅ |
| TC71 | Controlled ordinary candidates, g8 is attacked | castling is excluded and scan reports stalemate | `click_attackedCastleDestination_endsInStalemate` | ✅ |
| TC72 | Full pipeline with ordinary and castling moves available | Turn stays active, transit and castle destinations are highlighted | `click_castleAndOrdinaryMoveAvailable_keepsGameActive` | ✅ |
| TC73 | White executes a castle | selection and highlights are empty | `click_castle_clearsSelectionAndHighlights` | ✅ |
| TC74 | White executes a castle | neither side gains a captured piece | `click_castle_preservesCaptureLists` | ✅ |
| TC75 | Full pipeline after White attacks g8 | Black still has ordinary moves, but g8 is absent from highlights | `click_attackedCastle_omitsHighlight` | ✅ |

## End of a game integration (issue #73)

These cases come from issue [#73 feature: integration test the end of a game](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/73). They live in `EndOfGameIntegrationTest`, start from `Board.createStandard()` and use `PieceSelection(Board)`, so every move goes through the real `SafeMoves`, `CastlingMoves` and `PieceMoves`. Nothing is mocked. Each ending is reached by real play or by `resign()` / `agreeToDraw()`. The mid-game cases first check that e4 and e5 really hold the White and Black pawns; the boundary is the move or call that ends the game, and the click right after it.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC76 | Fool's Mate: f3 e5 g4 Qh4# | result is a `BLACK` win by `CHECKMATE` | `foolsMate_blackWinsByCheckmate` | :white_check_mark: |
| TC77 | Sam Loyd's ten-move stalemate, ending 10. Qe6 | result is a `STALEMATE` draw with no winner | `loydStalemate_endsInDrawWithNoWinner` | :white_check_mark: |
| TC78 | e4 e5, then White resigns | result is a `BLACK` win by `RESIGNATION` | `resignMidGame_opponentWins` | :white_check_mark: |
| TC79 | e4 e5, White resigns, then White tries Nf3 | board is unchanged and the result stays the same | `resignMidGame_noFurtherMoveAccepted` | :white_check_mark: |
| TC80 | e4 e5, then both agree to a draw | result is an `AGREEMENT` draw with no winner | `agreeToDrawMidGame_endsInDraw` | :white_check_mark: |
| TC81 | after Fool's Mate, click White's a2 pawn | nothing is selected or highlighted | `foolsMate_clickPieceAfterwards_selectsNothing` | :white_check_mark: |
| TC82 | after the Loyd stalemate, click Black's king on g6 | nothing is selected or highlighted | `loydStalemate_clickPieceAfterwards_selectsNothing` | :white_check_mark: |
| TC83 | after White resigns, click White's g1 knight | nothing is selected or highlighted | `resignMidGame_clickPieceAfterwards_selectsNothing` | :white_check_mark: |
| TC84 | after a draw is agreed, click White's g1 knight | nothing is selected or highlighted | `agreeToDrawMidGame_clickPieceAfterwards_selectsNothing` | :white_check_mark: |

`Turn` knows whose turn it is and turns a click on a square into either a selection or a move. Its public methods are `Turn(Board, PieceSelection)`, `click(Position)`, `getCurrentColor()`, `getCapturedBy(PieceColor)`, `resign()`, `agreeToDraw()` and `getResult()`. Captures and `getCapturedBy` were added for issue [#27 feature: capture a piece](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/27). `resign`, `agreeToDraw` and `getResult` were added for issue [#28 feature: resign or agree to a draw](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/28). Blocking clicks once the game is over was added for issue [#29 feature: end the game and start a new one](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/29).

The behavior comes from the acceptance criteria in issue [#26 feature: move a piece and switch turns](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/26). The tests use a real `Board` and a real `PieceSelection`. `LegalMoves` is an EasyMock mock, so the tests decide which squares are highlighted without needing the movement rules (#19 to #22).

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `board` in `Turn` | `Board` reference | any board; not `null` | the standard board, `null` |
| `selection` in `Turn` | `PieceSelection` reference | a selection on the same board; not `null` | a new selection, `null` |
| `position` in `click` | `Position` reference | any on-board square; not `null` | an own piece, an opponent's piece, a highlighted square, a square that is not highlighted, the square a piece just left, a separate but equal `Position`, `null` |
| Current color | enum state | `WHITE` or `BLACK` | `WHITE` (new turn), `BLACK` (after one move), `WHITE` again (after two moves) |
| Selected square | optional state | nothing selected, or one square | nothing selected, one square selected |
| Highlighted square clicked | square state | empty or holding an opponent's piece | empty, an opponent's piece, an own piece (a broken `LegalMoves`) |
| `capturer` in `getCapturedBy` | `PieceColor` reference | `WHITE` or `BLACK`; not `null` | `WHITE`, `BLACK`, `null` |
| Game result | optional state | still playing, or over | still playing, over by resignation, agreement, checkmate, or stalemate |

`Position` already rejects off-board squares (see [Position.md](Position.md)), so `click` has no off-board cases. A null argument throws `NullPointerException` with a message that names the argument.

A click on a highlighted square moves the selected piece there, clears the selection and passes the turn. Any other click goes to `PieceSelection.select` with the current color, so a player can only select, and therefore only move, a piece of their own color (see [PieceSelection.md](PieceSelection.md)). Highlights only exist while a piece is selected, so a move always has a piece to move.

## Step 4: Test cases
All tests are in `src/test/java/domain/TurnTest.java`.

### Methods under test: `Turn(Board board, PieceSelection selection)`, `getCurrentColor()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | new turn on the standard board | `getCurrentColor()` is `WHITE` | `constructor_newTurn_whiteMovesFirst` | ✅ |
| TC2 | construct with `null`, a new selection | `NullPointerException`: "board must not be null" | `constructor_nullBoard_throwsNullPointerException` | ✅ |
| TC3 | construct with the standard board, `null` | `NullPointerException`: "selection must not be null" | `constructor_nullSelection_throwsNullPointerException` | ✅ |

### Method under test: `click(Position position)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC4 | new turn; click the white pawn on (6,4); mock returns {(5,4), (4,4)} | (6,4) is selected; `getCurrentColor()` is still `WHITE` | `click_ownPiece_selectsWithoutSwitchingTurn` | ✅ |
| TC5 | (6,4) is selected; click the highlighted (4,4) | (4,4) holds a white pawn and (6,4) is empty | `click_highlightedSquare_movesPiece` | ✅ |
| TC6 | (6,4) is selected; click the highlighted (4,4) | `getSelected()` is `Optional.empty()` and `getHighlights()` is empty | `click_highlightedSquare_clearsSelection` | ✅ |
| TC7 | (6,4) is selected; click the highlighted (4,4) | `getCurrentColor()` is `BLACK` | `click_highlightedSquare_switchesTurnToBlack` | ✅ |
| TC8 | white moved (6,4) to (4,4); black selects (1,4) and clicks the highlighted (3,4) | (3,4) holds a black pawn and `getCurrentColor()` is `WHITE` | `click_blackMoves_switchesTurnBackToWhite` | ✅ |
| TC9 | (6,4) is selected; click (3,3), which is empty and not highlighted | the board is unchanged, (6,4) is still selected and `getCurrentColor()` is `WHITE` | `click_squareNotHighlighted_doesNotMove` | ✅ |
| TC10 | new turn; click the black pawn on (1,4) | nothing is selected, the board is unchanged and `getCurrentColor()` is `WHITE` | `click_blackPieceOnFirstTurn_doesNothing` | ✅ |
| TC11 | white moved (6,4) to (4,4); black clicks the white pawn on (4,4) | nothing is selected and `getCurrentColor()` is `BLACK` | `click_opponentPieceAfterMove_doesNothing` | ✅ |
| TC12 | white moved (6,4) to (4,4); black clicks the now empty (6,4) | nothing is selected, (6,4) is still empty and `getCurrentColor()` is `BLACK` | `click_squarePieceLeft_doesNothing` | ✅ |
| TC13 | (6,4) is selected; click a separate `new Position(4,4)` | (4,4) holds a white pawn and `getCurrentColor()` is `BLACK` | `click_separateEqualPosition_movesPiece` | ✅ |
| TC14 | new turn; `click(null)` | `NullPointerException`: "position must not be null" | `click_nullPosition_throwsNullPointerException` | ✅ |

TC9 to TC12 cover the acceptance criteria that a click on a square that isn't highlighted moves nothing and that nobody can move the opponent's pieces. TC1 and TC10 cover "white moves first".

### Captures (issue #27)
The capture tests play 1. e4 d5 2. exd5 from the standard board: white moves (6,4) to (4,4), black moves (1,3) to (3,3), then white selects (4,4) with highlights {(3,4), (3,3)} and clicks (3,3).

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC15 | 1. e4 d5; white clicks the highlighted (3,3) holding the black pawn | (3,3) holds the white pawn and (4,4) is empty | `click_highlightedOpponentPiece_capturesIt` | ✅ |
| TC16 | 1. e4 d5 2. exd5 | `getCapturedBy(WHITE)` is [black pawn] and `getCapturedBy(BLACK)` is empty | `click_capture_recordsCapturedPiece` | ✅ |
| TC17 | 1. e4 d5 2. exd5 | the board holds 31 pieces, one fewer than the 32 before the capture | `click_capture_leavesOneFewerPiece` | ✅ |
| TC18 | 1. e4 d5 2. exd5 | `getCurrentColor()` is `BLACK` | `click_capture_switchesTurn` | ✅ |
| TC19 | 1. e4 d5 2. exd5; the black queen on (0,3) is highlighted {(3,3)} and clicks (3,3) | (3,3) holds the black queen, `getCapturedBy(BLACK)` is [white pawn], `getCapturedBy(WHITE)` is still [black pawn] and `getCurrentColor()` is `WHITE` | `click_blackRecaptures_recordsWhitePiece` | ✅ |
| TC20 | new turn | `getCapturedBy(WHITE)` and `getCapturedBy(BLACK)` are empty | `getCapturedBy_newTurn_isEmpty` | ✅ |
| TC21 | white moved (6,4) to the empty (4,4) | `getCapturedBy(WHITE)` and `getCapturedBy(BLACK)` are empty | `click_moveToEmptySquare_capturesNothing` | ✅ |
| TC22 | (6,4) is selected and the mock wrongly highlights {(6,3)}, which holds a white pawn; click (6,3) | `IllegalArgumentException`: "to must not hold a piece of the same color"; both white pawns stay and `getCurrentColor()` is `WHITE` | `click_highlightedOwnPiece_throwsAndKeepsTurn` | ✅ |
| TC23 | new turn; `getCapturedBy(null)` | `NullPointerException`: "capturer must not be null" | `getCapturedBy_nullCapturer_throwsNullPointerException` | ✅ |

TC15 to TC19 cover the acceptance criteria that a capture removes the opponent's piece, leaves one fewer piece on the board, counts as the player's move and is recorded for that player. TC22 covers "a piece can never move onto a square holding a piece of its own color", even if `LegalMoves` highlights one by mistake.

### Resign or agree to a draw (issue #28)
These tests are in `src/test/java/domain/TurnResignDrawTest.java`, because `TurnTest` is close to the 400-line Checkstyle limit. `resign()` acts for the player whose turn it is, so the opponent wins. Confirming a resignation and accepting a draw happen in the UI; a cancelled resignation or a declined draw calls nothing, so the game continues with the same player to move (TC24).

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC24 | new turn | `getResult()` is `Optional.empty()` | `getResult_newTurn_isEmpty` | ✅ |
| TC25 | new turn; white calls `resign()` | the result has winner `BLACK` and reason `RESIGNATION` | `resign_white_blackWins` | ✅ |
| TC26 | white moved (6,4) to (4,4); black calls `resign()` | the result has winner `WHITE` and reason `RESIGNATION` | `resign_black_whiteWins` | ✅ |
| TC27 | new turn; `agreeToDraw()` | the result has no winner and reason `AGREEMENT` | `agreeToDraw_newTurn_endsInDraw` | ✅ |
| TC28 | white moved (6,4) to (4,4); `agreeToDraw()` on black's turn | the result has no winner and reason `AGREEMENT` | `agreeToDraw_blackTurn_endsInDraw` | ✅ |
| TC29 | white resigned; `resign()` again | `IllegalStateException`: "game is already over"; the winner is still `BLACK` | `resign_gameOver_throwsIllegalStateException` | ✅ |
| TC30 | white resigned; `agreeToDraw()` | `IllegalStateException`: "game is already over"; the winner is still `BLACK` | `agreeToDraw_afterResign_throwsIllegalStateException` | ✅ |
| TC31 | draw agreed; `resign()` | `IllegalStateException`: "game is already over"; the result is still a draw | `resign_afterDraw_throwsIllegalStateException` | ✅ |
| TC32 | white resigned | `getCurrentColor()` is still `WHITE` and the board is unchanged | `resign_white_keepsBoardAndTurn` | ✅ |

TC25 and TC26 cover "confirming ends the game with the opponent as the winner" for both players. TC27 and TC28 cover "accepting ends the game as a draw". TC29 to TC31 cover "both buttons are disabled once the game has ended" in the domain, in case a button is not disabled.

### End the game and start a new one (issue #29)
These tests are in `src/test/java/domain/TurnEndGameTest.java`. Once `getResult()` is present, `click` does nothing, so no piece can be selected or moved, and ending the game clears any selected piece so no highlights stay on the final board. The board itself is left as it was. A new game is a new `Turn` on `Board.createStandard()` with a new `PieceSelection`; the `New Game` button and the welcome screen are UI.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC33 | white resigned; click the white pawn on (6,4) | nothing is selected and the highlights are empty | `click_afterResign_selectsNothing` | ✅ |
| TC34 | draw agreed; click the white pawn on (6,4) | nothing is selected and the highlights are empty | `click_afterDraw_selectsNothing` | ✅ |
| TC35 | (6,4) is selected with highlights {(4,4)}; white calls `resign()` | nothing is selected and the highlights are empty | `resign_withSelectedPiece_clearsSelection` | ✅ |
| TC36 | (6,4) is selected with highlights {(4,4)}; `agreeToDraw()` | nothing is selected and the highlights are empty | `agreeToDraw_withSelectedPiece_clearsSelection` | ✅ |
| TC37 | (6,4) is selected with highlights {(4,4)}; draw agreed; click (4,4) | (6,4) still holds the white pawn, (4,4) is empty and `getCurrentColor()` is `WHITE` | `click_highlightedSquareAfterDraw_movesNothing` | ✅ |
| TC38 | white resigned in a game; a new `Turn` on a new standard board | `getResult()` is empty, `getCurrentColor()` is `WHITE`, no pieces are captured and the board is the standard position | `newTurn_afterFinishedGame_startsFresh` | ✅ |

TC33, TC34 and TC37 cover "after the game ends, the final board stays visible, and no piece can be selected or moved" for both kinds of ending. TC35 and TC36 make sure a piece selected before the ending doesn't stay highlighted. TC38 covers "a new game starts with the standard starting position, White to move, and no captured pieces".

### En passant and promotion during play (issues #23 and #24)
`Turn` now plays every move through `MoveExecutor`, and promotes a pawn that reaches its last row. A second constructor, `Turn(Board, PieceSelection, PromotionChooser)`, takes the object that asks the player for the piece. The two-argument constructor promotes to a queen. These tests use the real rules (`new SafeMoves(new PieceMoves()::from)`) and are in `src/test/java/domain/TurnSpecialMovesTest.java`. The requirements are in [special-moves-in-play.md](../requirements/special-moves-in-play.md).

| Input | Kind | Values tested |
|-------|------|---------------|
| `promotionChooser` | reference | one that records its color and returns a fixed piece, `null` |
| Row a pawn lands on | interval 0 to 7 | its last row, one row short |
| Color promoting | enum | `WHITE`, `BLACK` |

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC39 | standard board; 1. e4 a6 2. e5 d5 3. exd6 (en passant) | (2,3) holds the white pawn, (3,3) is empty, white has captured [black pawn], and it's Black's turn | `click_enPassant_capturesPawnBeside` | ✅ |
| TC40 | white king (7,7), black king (0,7), white pawn (1,0); chooser returns KNIGHT; white plays (1,0) to (0,0) | (0,0) holds a white knight, and the chooser was asked for `WHITE` | `click_whitePawnReachesLastRow_promotesToChosenPiece` | ✅ |
| TC41 | white king (7,7), black king (0,7), black pawn (6,0); chooser returns ROOK; white plays (7,7) to (7,6), black plays (6,0) to (7,0) | (7,0) holds a black rook, and the chooser was asked for `BLACK` | `click_blackPawnReachesLastRow_promotesInBlack` | ✅ |
| TC42 | white king (7,7), black king (0,7), white pawn (1,0), black rook (0,1); chooser returns QUEEN; white plays (1,0) to (0,1) | (0,1) holds a white queen and white has captured [black rook] | `click_pawnCapturesOntoLastRow_promotes` | ✅ |
| TC43 | the board from TC40 with the two-argument constructor; white plays (1,0) to (0,0) | (0,0) holds a white queen | `click_noChooserGiven_promotesToQueen` | ✅ |
| TC44 | standard board; chooser that fails if asked; white plays (6,4) to (4,4) | the pawn is on (4,4) and the chooser was never asked | `click_pawnShortOfLastRow_doesNotAskChooser` | ✅ |
| TC45 | `new Turn(board, selection, null)` | `NullPointerException`: "promotionChooser must not be null" | `constructor_nullPromotionChooser_throwsNullPointerException` | ✅ |

### Checkmate (issue #49)

These tests use real `SafeMoves` and are in `src/test/java/domain/TurnCheckmateTest.java`. A completed move is
executed, captured pieces are removed, promotion is completed, selection is cleared, and the turn is passed before
the new current player's legal moves and check status are evaluated.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC46 | White plays Qc5-b6, leaving Black with no legal move but no check | result is absent or has a non-`CHECKMATE` reason | `click_noLegalMoveWithoutCheck_doesNotEndWithCheckmate` | :white_check_mark: |
| TC47 | Fool's mate ends with 2...Qh4# | result reason is `CHECKMATE` and winner is `BLACK` | `click_foolsMate_endsWithBlackWinner` | :white_check_mark: |
| TC48 | Black is checked by Ra1-a8+ but its king can leave the eighth rank | result remains empty | `click_checkWithKingEscape_doesNotEndGame` | :white_check_mark: |
| TC49 | Black is checked by Ra6-a7+ but can capture the unprotected rook | result remains empty and Kxa7 is legal | `click_checkWithAttackerCapture_doesNotEndGame` | :white_check_mark: |
| TC50 | Black is checked by Ra1-a8+ but its knight can block on b8 or d8 | result remains empty and both blocks are legal | `click_checkWithBlockingMove_doesNotEndGame` | :white_check_mark: |
| TC51 | White delivers back-rank mate with Ra1-a8# | result reason is `CHECKMATE` and winner is `WHITE` | `click_backRankMate_endsWithWhiteWinner` | :white_check_mark: |
| TC52 | White plays b7-b8=Q# | promotion is completed first; b8 holds a White queen and the result is checkmate | `click_promotionDeliversMate_promotesBeforeEnding` | :white_check_mark: |
| TC53 | Fool's mate completes while the mating queen was selected | selected square and highlights are empty after checkmate | `click_checkmate_clearsSelectionAndHighlights` | :white_check_mark: |
| TC54 | Fool's mate, then click White's a2 pawn | nothing becomes selected | `click_pieceAfterCheckmate_selectsNothing` | :white_check_mark: |
| TC55 | Fool's mate, snapshot the board, then try a2-a3 | all 64 squares still match the final position | `click_moveAfterCheckmate_keepsFinalBoard` | :white_check_mark: |

### Stalemate (issue #50)

These tests use real `SafeMoves` and are in `src/test/java/domain/TurnStalemateTest.java`. They exercise all four
combinations of legal-move availability and check state without duplicating the whole-board move scan.

| Has a legal move | In check | Expected outcome | Coverage |
|------------------|----------|------------------|----------|
| yes | no | game remains active | TC57 |
| yes | yes | game remains active | TC59 |
| no | yes | checkmate | TC58 and existing TC47/TC51 |
| no | no | stalemate draw | TC56 and TC60 |

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC56 | Black king a8, White king c6, White queen c5; White plays Qc5-b6 | result has no winner and reason `STALEMATE` | `click_blackStalemated_endsInDraw` | :white_check_mark: |
| TC57 | Black king a8, White king c6, White queen d6; White plays Qd6-d7 | Black has exactly one legal move, Kb8; result remains empty | `click_oneLegalMoveRemains_doesNotEndGame` | :white_check_mark: |
| TC58 | Fool's mate ends with 2...Qh4# | result remains a Black `CHECKMATE` win, not stalemate | `click_noLegalMoveWhileChecked_remainsCheckmate` | :white_check_mark: |
| TC59 | Black king a8, White king c6, White queen c7; White plays Qc7-c8+ | Black has exactly one legal escape, Ka7; result remains empty | `click_checkWithOneEscape_doesNotEndGame` | :white_check_mark: |
| TC60 | White king h1 and pawn g2, Black king f3 and queen f4; g2-g3 Qf4xg3 | White is stalemated; result has no winner and reason `STALEMATE` | `click_whiteStalemated_endsInDraw` | :white_check_mark: |
| TC61 | Qc5-b6 stalemate while the queen was selected | selection and highlights are empty | `click_stalemate_clearsSelectionAndHighlights` | :white_check_mark: |
| TC62 | after Qc5-b6 stalemate, click Black's king on a8 | nothing becomes selected | `click_pieceAfterStalemate_selectsNothing` | :white_check_mark: |
| TC63 | compare all 64 squares after Qc5-b6 with the expected completed position | stalemate detection leaves the final board unchanged | `click_stalemate_keepsFinalBoard` | :white_check_mark: |

### Material score (our invented feature)

`getMaterialAdvantage(PieceColor)` passes the question on to the turn's `CapturedPieces`, the same way `getCapturedBy` does. See [material-score.md](../requirements/material-score.md). The tests are in `src/test/java/domain/TurnMaterialTest.java` and play real moves with real `SafeMoves`.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC85 | a new game | 0 for `WHITE` and 0 for `BLACK` | `getMaterialAdvantage_newGame_isEven` | :white_check_mark: |
| TC86 | 1. e4 d5 2. exd5 (White captures a pawn) | 1 for `WHITE` and -1 for `BLACK` | `getMaterialAdvantage_afterWhiteCapturesPawn_whiteAheadByOne` | :white_check_mark: |
| TC87 | white pawn on b7, black rook on a8, kings on e1 and h8; 1. b8=Q+ Rxb8 | -1 for `WHITE` and 1 for `BLACK`: the captured queen was a pawn | `getMaterialAdvantage_promotedQueenCaptured_countsAsPawn` | :white_check_mark: |
