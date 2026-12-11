# Material Score (our team's invented feature)

`docs/requirements/game-rules.md` lists "our team's invented feature" as a later feature. This is it.

## User Story

As a player, I want to see who is ahead in captured material and by how much, so that I can tell at a glance who is winning the exchange without counting the captured pieces myself.

## Definitions

- Each piece type has a point value: pawn 1, knight 3, bishop 3, rook 5, queen 9. A king is worth 0, because it is never captured.
- A player's material is the sum of the values of the pieces that player has captured.
- A player's **material advantage** is their material minus their opponent's material. It is positive when they are ahead, negative when they are behind, and 0 when the material is even.
- The score counts captures only. A promoted pawn still counts as a pawn if it is captured later, because what the player lost was a pawn.

## Acceptance Criteria

- At the start of a game the material is even.
- Capturing a piece adds its value to the capturer's material at once.
- Each player's advantage is the negative of the other's, so both always agree on who is ahead.
- The stats panel shows "Material is even" when neither player is ahead. Otherwise it shows the leading player's name and color and how many points they are ahead by, for example "Alice (White) is ahead by 3".
- The text comes from the bundles, in English and Chinese.
- The score keeps showing after the game ends.
- Nothing about move rules, turns or the end of the game changes.

## Use Case: Watch the Material Score

### Actor

Both players, during a game.

### Main Flow

1. The game starts and the stats panel shows "Material is even".
2. White captures a black knight. The panel shows "Alice (White) is ahead by 3".
3. Black captures a white rook. The panel shows "Bob (Black) is ahead by 2".
4. White captures a black bishop. The panel shows "Material is even".

## Design

- A new class, `domain.Material`, gives the value of a piece type.
- `CapturedPieces.getMaterialAdvantage(PieceColor)` works out the advantage from the pieces it already keeps.
- `Turn.getMaterialAdvantage(PieceColor)` passes the question on, the same way `Turn.getCapturedBy` does.
- `GameStatsView` shows the score in a new `material-balance` label and updates it in `refresh()`.

None of the existing classes change shape. Each gets one new method, or one new label.
