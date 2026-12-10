# BVA: `domain.move.MoveExecutor`

`MoveExecutor` plays one move on a board, including en passant. It's used by `Turn` for the real move and by `SafeMoves` to try a move on a copy, so both handle en passant the same way. It covers part of issue [#23](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/23); the requirements are in [special-moves-in-play.md](../requirements/special-moves-in-play.md).

Its public method is `static Optional<Piece> execute(Board board, Move move)`. It moves the piece and returns the captured piece, if any. An en passant move removes and returns the pawn beside the destination. A castling attempt is validated before it moves the king and rook, then returns an empty capture.

## Steps 1-3: Input analysis
| Input | Kind | Values tested |
|-------|------|---------------|
| Kind of move | partition | a move to an empty square, a normal capture, en passant for each color, a pawn moving straight past a pawn that just double-stepped |
| `board`, `move` | references | non-`null`, `null` |

## Step 4: Test cases
All tests are in `src/test/java/domain/move/MoveExecutorTest.java`.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | standard board; (6,4) to (4,4) | (4,4) holds the white pawn, (6,4) is empty, returns empty | `execute_toEmptySquare_movesAndCapturesNothing` | ✅ |
| TC2 | white rook (7,0), black knight (0,0); (7,0) to (0,0) | (0,0) holds the white rook, returns the black knight | `execute_ontoOpponent_returnsCapturedPiece` | ✅ |
| TC3 | white pawn (3,4); black pawn just moved (1,3) to (3,3); (3,4) to (2,3) | (2,3) holds the white pawn, (3,3) and (3,4) are empty, returns the black pawn | `execute_whiteEnPassant_removesPawnBeside` | ✅ |
| TC4 | black pawn (4,3); white pawn just moved (6,4) to (4,4); (4,3) to (5,4) | (5,4) holds the black pawn, (4,4) is empty, returns the white pawn | `execute_blackEnPassant_removesPawnBeside` | ✅ |
| TC5 | the board from TC3; (3,4) straight to (2,4) | (2,4) holds the white pawn, the black pawn stays on (3,3), returns empty | `execute_pawnMovesStraight_leavesPawnBeside` | ✅ |
| TC6 | `board` is `null`, or `move` is `null` | `NullPointerException`: "board must not be null" / "move must not be null" | `execute_nullArgument_throwsNullPointerException` | ✅ |

## Castling

See [Castling requirements](../requirements/castling.md). These cases live in `MoveExecutorCastlingTest`.

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC7 | White e1 to g1, legal kingside castle | moves the king to g1 and rook to f1 | `execute_whiteKingside_movesKingAndRook` | ✅ |
| TC8 | White e1 to g1 with f1 occupied | rejects before changing board, history or rights | `execute_blockedCastle_leavesBoardUnchanged` | ✅ |
| TC9 | White e1 to c1, legal queenside castle | moves both pieces to c1/d1 | `execute_whiteQueenside_movesKingAndRook` | ✅ |
| TC10 | Black e8 to g8, legal kingside castle | moves both pieces to g8/f8 | `execute_blackKingside_movesKingAndRook` | ✅ |
| TC11 | Black e8 to c8, legal queenside castle | moves both pieces to c8/d8 | `execute_blackQueenside_movesKingAndRook` | ✅ |
| TC12 | legal castle after an earlier move | lastMove records king origin and destination | `execute_castle_recordsKingMoveLast` | ✅ |
| TC13 | legal castle | returns no capture | `execute_castle_returnsNoCapture` | ✅ |
| TC14 | king makes ordinary one-square move with home rooks present | moves only the king | `execute_ordinaryKingMove_leavesRooksInPlace` | ✅ |
| TC15 | king attempts a same-rank two-file move away from home | rejects the attempt | `execute_offHomeCastleAttempt_rejectsMove` | ✅ |
| TC16 | legal castle with both of the mover's rights initially available | both rights are revoked immediately after the castle | `execute_castle_revokesBothRights` | ✅ |
| TC17 | rook moves two files from e1 to g1 | moves only the rook on e1 | `execute_rookMovesTwoFiles_keepsOrdinaryMove` | ✅ |
| TC18 | both castles are legal and the move requests c1 | executes the requested queenside castle | `execute_bothSidesReady_usesRequestedDestination` | :x: |
| TC19 | White king returned to e1 and both the path and rook are ready | rejects the castle because the right is gone | `execute_rightRevoked_rejectsClearCastle` | :x: |
