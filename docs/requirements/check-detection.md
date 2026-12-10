# Check Detection

Issue: [#48 feature: detect check](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48)

## User Story

As a player, I want the game to detect check and reject moves that leave my king in check, so that every move follows the rules.

## Definitions

- A side is in check when its king's square is attacked by at least one opposing piece in the board state being evaluated.
- An attack follows a piece's capture pattern. It is not filtered out merely because the attacking piece is pinned to its own king.
- A pawn attacks one square diagonally forward. It does not attack the squares directly in front of it.
- A knight attacks its on-board jump destinations, regardless of intervening pieces.
- A king attacks each on-board neighbouring square.
- A bishop, rook, or queen attacks along each of its lines only as far as the first occupied square. No square beyond that blocker is attacked.

## Acceptance Criteria

- Check is reported when a king is attacked by an opposing pawn, knight, bishop, rook, queen, or king.
- Check is not reported when no opposing piece attacks the king.
- A sliding piece does not attack the king through either a friendly or an opposing blocker.
- Checking whether a side is in check does not change the board.
- A king cannot move onto a square attacked by the opponent.
- A move is rejected if its resulting board would leave the moving player's king in check, including a move that exposes a previously blocked line of attack.
- An en passant capture is rejected if removing the captured pawn would expose the moving player's king.
- A rejected move leaves the board and the current turn unchanged.
- The game screen indicates when the current player is in check and removes that indication when it no longer applies.

## Use Case: Detect Check

### Actor

The game, asking whether one side's king is currently in check.

### Preconditions

- The board contains exactly one king of the color being evaluated.

### Main Flow

1. The game asks whether the king of a given color is in check.
2. The system locates that king.
3. The system examines the opposing pieces using their attack patterns.
4. An occupied square ends a bishop's, rook's, or queen's attack along that line.
5. If at least one opposing piece attacks the king's square, the system reports check.

### Alternate Flow 5.a: The King Is Not Attacked

1. No opposing piece attacks the king's square.
2. The system reports that the side is not in check.

### Postconditions

- The board is unchanged.

## Use Case: Reject a Move That Leaves the King in Check

### Actor

The player whose turn it is.

### Preconditions

- The attempted move satisfies the selected piece's movement and capture rules.
- The moving player's king is present on the board.

### Main Flow

1. The system evaluates the complete board state that would result from the move.
2. For a capture, the captured piece is absent from that resulting state.
3. For en passant, the captured pawn is removed from its adjacent square before check is evaluated.
4. The system determines whether the moving player's king is attacked in the resulting state.
5. If the king is not attacked, the move may be completed.

### Alternate Flow 5.a: The Resulting Position Is Check

1. The moving player's king is attacked in the resulting state.
2. The system rejects the move.
3. The board and the current turn remain unchanged.

## Use Case: Indicate Check

### Actor

The current player.

### Preconditions

- The game screen is displaying a game in progress.

### Main Flow

1. The game determines whether the current player's king is in check.
2. If it is, the game screen displays a check indication.
3. When the displayed game state changes, the indication is recalculated.

### Alternate Flow 2.a: The Current Player Is Not in Check

1. The game screen does not display a check indication.

## Delivery Scope

- PR 1 implements check detection and its TDD tests.
- PR 2 integrates the detector with move legality, en passant, and the game-screen indication.

## Out of scope

Checkmate, stalemate, castling, and deciding the visual design of the check indication.