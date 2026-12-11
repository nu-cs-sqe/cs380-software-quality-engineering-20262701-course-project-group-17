# Design: Game Setup Phase

This design implements the requirements in [requirements/game-setup.md](../requirements/game-setup.md). The class diagram source is [game-setup.puml](game-setup.puml); you can render it with PlantUML or the IntelliJ PlantUML plugin.

## Layers
The code is split into two packages.

- `domain` holds all of the game logic and never imports Swing. Everything in it is built with TDD and covered by BVA, coverage, and mutation testing.
- `ui` holds the Swing views and a thin controller. Views aren't held to the coverage and mutation targets, which is exactly why logic shouldn't live there.

## Domain classes
| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Position` | Immutable square on the board (`row`, `col` in 0..7). Rejects off-board values. Value equality. | Kris |
| `PieceType` (enum) | KING, QUEEN, ROOK, BISHOP, KNIGHT, PAWN | Kris |
| `PieceColor` (enum) | WHITE, BLACK | Kris |
| `Piece` | Immutable (type, color) pair with value equality and `isSameColorAs`. | Kris |
| `Board` | Owns the 8×8 grid: `getPiece`, `isEmpty`, `placePiece`, plus static factory `Board.createStandard()` for the starting position. | Max |
| `Player` | Name (trimmed, must contain between 1 and 30 characters) and color. | Cindy |
| `Game` | Built from two names: creates the players (White/Black), creates the standard board, sets the current player to White. Exposes `getBoard()`, `getCurrentPlayer()`, `getWhitePlayer()`, `getBlackPlayer()`. | Cindy |

## Design decisions
1. For now, `Piece` is a single class rather than six subclasses. Setup only needs to know a piece's type and color. Once we add movement, each `PieceType` will get its own move rule, so we'll add classes when there's actually behavior to put in them. Until then, six empty subclasses would just be clutter.
2. `Position` validates itself. Every other class can assume a `Position` is on the board, so `Board` never needs its own bounds checks.
3. `Board.createStandard()` is a static factory. Tests can still create an empty `new Board()` and place pieces wherever they like, which we'll need later for check, castling, and en passant scenarios.
4. `Board.getPiece` returns `Optional<Piece>` instead of `null`, following *Clean Code* Ch. 7.
5. The UI never changes domain objects directly. `BoardController` reads the board through `getPiece(Position)`, and later it will pass clicks on to `Game`.
6. Locale support (an A-grade requirement) is built into the UI from the start. Every string the user sees comes from a `ResourceBundle` (`messages_en.properties`, `messages_zh.properties`, and so on), and `language.Languages` reads the supported languages from `languages.txt`, so adding a language means adding one properties file and one line to `languages.txt`, changing no code.

## Dependency order
`Position` and `Piece` come first, then `Board`, then `Player` and `Game`, and finally the UI. Kris's PRs should merge first so that Max can build `Board` on top of them. Nobody has to sit and wait, though. Following the Week 5 guidance, anyone whose class depends on unfinished work can first agree on the method signatures above, then add an empty placeholder version of that class to their own feature branch and stub it in tests. The placeholder gets deleted when the real class is pulled in from `main`.

# Design: Select a Piece

This design implements issue #25. The class diagram source is [select-piece.puml](select-piece.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `LegalMoves` (interface) | `from(Board, Position)` returns the squares the piece on that position can move to. The movement rules (#19 to #22) will implement it. | Max |
| `PieceSelection` | Remembers the selected square and its highlighted moves. `select(Position, PieceColor)` selects an own piece, deselects the selected piece, switches to another own piece, and ignores every other click. It only reads the board. | Max |

## Design decisions
1. The turn is passed into `select` as a `PieceColor`, so `PieceSelection` doesn't depend on `Game` and can't change the turn.
2. Legal moves sit behind the `LegalMoves` interface, so selection can be built and tested with an EasyMock mock before any movement rule exists.
3. `getHighlights` returns an unmodifiable copy (`Set.copyOf`), so nothing outside can change the highlights.

# Design: Move a Piece and Switch Turns

This design implements issue #26. The class diagram source is [move-piece.puml](move-piece.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Board` | New `movePiece(from, to)`: puts the piece on `to` and empties `from`. | Max |
| `PieceSelection` | New `clear()`: empties the selection after a move. | Max |
| `Turn` | Holds the current color (White first). `click(Position)` moves the selected piece when the square is highlighted, then clears the selection and passes the turn. Every other click is a selection. | Max |

## Design decisions
1. A move is only allowed onto a highlighted square, so `Turn` never checks movement rules itself. The rules stay behind `LegalMoves`.
2. `Turn` is the one place that changes the current color. When `Game` (Cindy) is built, it can keep a `Turn` and map `getCurrentColor()` to the white or black `Player`.
3. Showing the new turn on the game screen is UI wiring and will be done when the Swing views are merged.

# Design: Capture a Piece

This design implements issue #27. The class diagram source is [capture-piece.puml](capture-piece.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Board` | `movePiece(from, to)` now returns the captured piece as an `Optional<Piece>` and rejects a move onto a piece of the same color. | Max |
| `CapturedPieces` | Remembers every captured piece. `getCapturedBy(PieceColor)` returns the pieces that player has taken, in capture order, as an unmodifiable list. | Max |
| `Turn` | Adds each captured piece to its `CapturedPieces`, and exposes `getCapturedBy(PieceColor)` for the game screen. | Max |

## Design decisions
1. A capture is just a move onto an opponent's piece, so it goes through the same highlighted-square click as #26 and passes the turn the same way. Which captures are legal stays behind `LegalMoves`.
2. `Board` is the last guard against a move onto its own color, so even a wrong highlight can't remove a player's own piece.
3. A captured piece always belongs to the other player, so `CapturedPieces` only stores pieces and works out the capturer from their color.
4. Showing the captured pieces on the game screen is UI wiring and will be done when the Swing views are merged.

# Design: Resign or Agree to a Draw

This design implements issue #28. The class diagram source is [resign-draw.puml](resign-draw.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `EndReason` (enum) | Why the game ended: `RESIGNATION` or `AGREEMENT`. Checkmate and stalemate can be added when those features are built. | Max |
| `GameResult` | Immutable result of a finished game. `win(winner, reason)` and `draw(reason)` create it; `getWinner()` is empty for a draw. | Max |
| `Turn` | New `resign()` ends the game with the opponent of the current player as the winner. New `agreeToDraw()` ends it as a draw. `getResult()` is empty while the game is still going. Both methods throw `IllegalStateException` once the game is over. | Max |

## Design decisions
1. `Turn` already knows whose turn it is, so it acts for the player whose turn it is. Nobody has to pass in a color, and a player can't resign for the opponent.
2. Asking for confirmation and asking the opponent to accept the draw are dialogs, so they belong to the UI. The domain is only told about a confirmed resignation or an accepted draw. A cancelled resignation or a declined draw calls nothing, so the game simply continues with the same player to move.
3. `getResult()` returns an `Optional<GameResult>`, following *Clean Code* Ch. 7. The UI disables both buttons when the result is present, and `Turn` still refuses a second ending in case a button is not disabled.
4. Showing the result and blocking moves after the game ends belong to issue #29 (end the game and start a new one). When `Game` (Cindy) is built, it can map the winning color to the white or black `Player`.

# Design: End the Game and Start a New One

This design implements issue #29. The class diagram source is [end-game.puml](end-game.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Turn` | `click(Position)` does nothing once the game is over. `resign()` and `agreeToDraw()` also clear the selected piece, so the final board shows no highlights. | Max |

## Design decisions
1. `Turn` already holds the result, so it is the one place that blocks moves. The board view doesn't need its own check, and a click that slips through still changes nothing.
2. A click after the game ends is ignored instead of throwing, because clicking the final board is a normal thing for a player to do.
3. No new class is needed for a new game. The `New Game` button returns to the welcome screen, and starting from there creates a new `Board.createStandard()`, `PieceSelection` and `Turn`, so nothing from the old game carries over.
4. Showing the winner's name, color and reason, and the `New Game` button, are UI wiring and will be done when the Swing views are merged. The names come from Cindy's `Game`, which can map the winning color to its `Player`. Checkmate and stalemate add their own `EndReason` values when those features are built, and they end the game through the same result, so they are blocked the same way.

