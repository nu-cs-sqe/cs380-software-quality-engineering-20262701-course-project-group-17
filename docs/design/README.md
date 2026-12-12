# Design: Game Setup Phase

This design implements the requirements in [requirements/game-setup.md](../requirements/game-setup.md). The class diagram source is [game-setup.puml](game-setup.puml); you can render it with PlantUML or the IntelliJ PlantUML plugin.

## Layers
The code is split into three packages.

- `domain` (with `domain.move` for the movement rules and `domain.piece` for pieces) holds all of the game logic and never imports Swing. Everything in it is built with TDD and covered by BVA, coverage, and mutation testing.
- `language` holds `Languages`, which lists the supported locales and loads their message bundles. It has no Swing either.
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
| `Game` | Built from two names: creates the players (White/Black) and the standard board. Exposes `getBoard()`, `getWhitePlayer()`, `getBlackPlayer()`. Whose turn it is lives in `Turn`. | Cindy |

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
2. `Turn` is the one place that changes the current color. `Game` only holds the players and the board, so the game screen maps `getCurrentColor()` to the white or black `Player` from `Game`.
3. `GameStatsView` shows whose turn it is and refreshes after every click.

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
4. `GameStatsView` lists the pieces each player has captured.

# Design: Resign or Agree to a Draw

This design implements issue #28. The class diagram source is [resign-draw.puml](resign-draw.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `EndReason` (enum) | Why the game ended: `RESIGNATION` or `AGREEMENT` from this feature, and `CHECKMATE` or `STALEMATE` from the check features below. | Max |
| `GameResult` | Immutable result of a finished game. `win(winner, reason)` and `draw(reason)` create it; `getWinner()` is empty for a draw. | Max |
| `Turn` | New `resign()` ends the game with the opponent of the current player as the winner. New `agreeToDraw()` ends it as a draw. `getResult()` is empty while the game is still going. Both methods throw `IllegalStateException` once the game is over. | Max |

## Design decisions
1. `Turn` already knows whose turn it is, so it acts for the player whose turn it is. Nobody has to pass in a color, and a player can't resign for the opponent.
2. Asking for confirmation and asking the opponent to accept the draw are dialogs, so they belong to the UI. The domain is only told about a confirmed resignation or an accepted draw. A cancelled resignation or a declined draw calls nothing, so the game simply continues with the same player to move.
3. `getResult()` returns an `Optional<GameResult>`, following *Clean Code* Ch. 7. The UI disables both buttons when the result is present, and `Turn` still refuses a second ending in case a button is not disabled.
4. Showing the result and blocking moves after the game ends belong to issue #29 (end the game and start a new one). `GameStatsView` maps the winning color to the white or black `Player` from `Game`.

# Design: End the Game and Start a New One

This design implements issue #29. The class diagram source is [end-game.puml](end-game.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Turn` | `click(Position)` does nothing once the game is over. `resign()` and `agreeToDraw()` also clear the selected piece, so the final board shows no highlights. | Max |

## Design decisions
1. `Turn` already holds the result, so it is the one place that blocks moves. The board view doesn't need its own check, and a click that slips through still changes nothing.
2. A click after the game ends is ignored instead of throwing, because clicking the final board is a normal thing for a player to do.
3. No new domain class is needed for a new game. Starting from the welcome screen creates a new `Game` (with `Board.createStandard()`), and `MainView` creates a new `PieceSelection` and `Turn`, so nothing from the old game carries over. The `New Game` button on the game screen builds a new `Game` with the same two player names and hands it to the listener `Main` registers with `addNewGameListener`. `Main` then swaps in a new `MainView` the same way Start Game does. This works mid-game and after any result, and the old board, selection and result are dropped with the old view.
4. `GameStatsView` shows the winner's name, color and reason, or the draw and its reason, and `MainView` disables Resign and Offer Draw once the result is present. Checkmate and stalemate end the game through the same `GameResult`, so moves are blocked the same way.

# Design: En Passant and Promotion During Play

This design connects the rules for issues [#23](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/23) and [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/24) to a real game. The rules themselves are in [piece-movement.md](piece-movement.md).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `MoveExecutor` | `execute(board, move)` plays one move on the board, including en passant (removes the pawn beside) and castling (moves the rook too), and returns the captured piece. `Turn` and `SafeMoves` both use it, so a move is played the same way when it is tried and when it is made. | Kris |
| `PromotionChooser` (interface) | `choose(PieceColor)` returns the piece type a pawn becomes. | Kris |
| `Turn` | New constructor `Turn(board, selection, promotionChooser)`. After a move it asks the chooser when `Promotion.isDue`. The two-argument constructor always picks a queen. | Kris |
| `PromotionDialog` (ui) | Implements `PromotionChooser` with a Swing option dialog. Closing the dialog picks a queen. | Kris |

## Design decisions
1. The choice of piece is a dialog, so it sits behind `PromotionChooser`. `Turn` stays free of Swing and its tests pass in a lambda.

# Design: Check, Checkmate and Stalemate

This design implements issues [#48 detect check](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48), [#49 detect checkmate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/49) and [#50 detect stalemate](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/50). The class diagram source is [check-checkmate-stalemate.puml](check-checkmate-stalemate.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `CheckDetector` | `isInCheck(board, color)` is true when any piece's ordinary moves (`PieceMoves`) reach that color's king. The board must hold exactly one king of that color. | Cindy |
| `SafeMoves` | A `LegalMoves` decorator. It plays each candidate move on `Board.copy()` with `MoveExecutor` and keeps only the moves that don't leave the mover's own king in check. | Kris |
| `LegalMoves.hasAnyFor` | Default method: true when any piece of that color has at least one move. | Cindy |
| `PieceSelection` | New `hasAnyLegalMove(color)` asks its `LegalMoves`, so highlights and the end-of-game scan use the same rules. | Cindy |
| `Turn` | After each move, if the player to move has no legal move, ends the game: `CHECKMATE` with the mover as winner when that player is in check, otherwise a `STALEMATE` draw. | Cindy |
| `GameStatsView` (ui) | Shows "Check" while the player to move is in check, and the checkmate or stalemate result when the game ends. | Cindy |

## Design decisions
1. Check is worked out from the board each time instead of being stored, so it can never be out of date.
2. Illegal moves are filtered once, in `SafeMoves`, for every piece. The movement rules stay simple and only know how their own piece moves.
3. `CheckDetector` uses plain `PieceMoves`, never `SafeMoves` or castling. A piece that is pinned still attacks, and asking castling whether a square is attacked can't loop back into castling.
4. Checkmate and stalemate end the game through the same `GameResult` as resigning, so the end-of-game rules from #29 apply to them without extra code.

# Design: Castling

Castling (issue [#51](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51), Cindy) has its own design file, [castling.md](castling.md): `CastlingSide`, the castling rights in `Board`, `CastlingMoves`, and castling in `MoveExecutor` and `SafeMoves`. The standard `PieceSelection(Board)` constructor builds `new SafeMoves(new CastlingMoves(new PieceMoves()::from))`. On `main`, `MainView` still builds its selection with `new SafeMoves(new PieceMoves()::from)`, so the app doesn't offer castling yet. PR #89 switches `MainView` to `PieceSelection(Board)`.

# Design: Material Score

This design implements our material score feature ([requirements/material-score.md](../requirements/material-score.md)). The class diagram source is [material-score.puml](material-score.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Material` | `valueOf(PieceType)`: pawn 1, knight 3, bishop 3, rook 5, queen 9, king 0. | Kris |
| `CapturedPieces` | New `getMaterialAdvantage(color)`: the value that color has captured minus the value its opponent has captured. A promoted piece counts as a pawn. | Kris |
| `Turn` | New `getMaterialAdvantage(color)` passes the question on to its `CapturedPieces`. | Kris |
| `GameStatsView` (ui) | Shows "Material is even" or who is ahead and by how many points. | Kris |

## Design decisions
1. The score is worked out from the captured pieces, which `Turn` already keeps, so there is no second score to keep in step.
2. `Piece` remembers that it was promoted, so a captured promoted queen is still scored as the pawn it was.

# Design: Languages

This design implements issues [#52 select the UI language](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52), [#53 localized ResourceBundles](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/53) and [#54 language selector](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54). It is part of the game screen diagram, [game-screen.puml](game-screen.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `messages*.properties` | One bundle per language (`messages_en`, `messages_zh`) plus the default `messages`. Each bundle has a `language.name`, the language's name in that language. | Kris |
| `Languages` | Holds the supported locales; the first one is the default. `resolve(locale)` falls back to the default for an unsupported language, `messagesFor(locale)` loads its bundle, and `displayName(locale)` reads its `language.name`. `Languages.standard()` gives English and Chinese. | Kris |
| `WelcomeView` (ui) | Shows a language selector. Choosing a language translates the welcome screen at once, and the chosen bundle is passed on with the new `Game`. | Kris, Cindy |
| `Main` (ui) | Builds the welcome screen from `Languages.standard()` and opens the game screen in the chosen language. | Kris |

## Design decisions
1. Every string the user sees comes from a bundle, and the views are handed the bundle, so no view picks a language itself.
2. The language is chosen once, on the welcome screen, before the game starts. Changing it in the middle of a game isn't required.
3. Adding a language means adding a properties file and adding its locale to the list in `Languages.standard()`. PR #88 moves that list into `src/main/resources/languages.txt`, so that a new language needs no code change at all.

# Design: Game Screen

This section shows how the Swing classes fit together on `main`. The class diagram source is [game-screen.puml](game-screen.puml).

| Class | Responsibility | Owner |
|-------|----------------|-------|
| `Main` | Opens the window on the Swing event thread with the welcome screen, then swaps in the game screen when a game starts. It swaps in a new game screen again when New Game is clicked. | Cindy, Kris |
| `WelcomeView` | Two name fields, the language selector and Start Game. It builds the `Game`, which checks the names, and shows the error message when `Game` rejects them, growing the window if the message needs more room. | Cindy, Kris |
| `MainView` | The game screen. It creates the `PieceSelection` and `Turn` for the `Game`'s board and lays out the board (kept square by `SquareLayout`), a fixed-width stats panel and the Resign, Offer Draw and New Game buttons. After every click or action it refreshes the board and the stats, and it disables Resign and Offer Draw once the game is over. New Game passes a fresh `Game` with the same players to `Main`. | Cindy |
| `BoardView` | 8×8 grid of buttons that shows the pieces as images, colors the selected square and its legal moves, and reports which square was clicked. It starts at 72 px squares and rescales the pieces when the window is resized. | Cindy |
| `PieceImages` | Loads the piece PNGs from `resources/images` once and gives each piece as an icon scaled to the square size, sharp on Retina screens. The icon's description is the piece's chess symbol. | Max |
| `SquareLayout` | Keeps the board square and centered when the window isn't square. | Max |
| `BoardController` | Passes a clicked square on to `Turn`. | Cindy |
| `GameStatsView` | Shows both players, whose turn it is (hidden once the game is over), the captured pieces, the material score and the status (in progress, check or the result). Long lines wrap instead of widening the panel. | Cindy |
| `GameDialogs` / `SwingGameDialogs` | Ask to confirm a resignation, ask the opponent to accept a draw, and give the `PromotionChooser`. Tests use a fake `GameDialogs` instead of real dialogs. | Cindy, Max |

## Design decisions
1. The views only read the domain and pass clicks and confirmed actions to `Turn`. All rules stay in `domain`, where they are tested with BVA, coverage and mutation testing.
2. The game screen reads `Turn` and `Game` again after every change instead of being told what changed, which keeps the views simple.
3. `BoardView` gets the move targets and the selected square from `PieceSelection` on every refresh, so it keeps no selection state of its own.
