# BVA: `domain.Game`

`Game` coordinates the setup of a new chess game. Its public methods come from the design in [design/README.md](../design/README.md):
`Game(String, String)`, `getBoard()`, `getWhitePlayer()`,`getBlackPlayer()` and `getCurrentPlayer()`.

A new `Game` creates two players, assigns White to Player 1 and Black to Player 2, creates a standard board, 
and makes the White player the current player.

## Steps 1-3: Input analysis

| Input / State              | Kind                                       | Valid range                                          | Values tested                                                                                               |
|----------------------------|--------------------------------------------|------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|
| `player1Name`              | `String` reference / trimmed string length | non-`null`; after trimming, length 1 to 30 inclusive | `null`, `""`, whitespace only, length 1, nominal name, length 30, raw length 32 that trims to 30, length 31 |
| `player2Name`              | `String` reference / trimmed string length | non-`null`; after trimming, length 1 to 30 inclusive | `null`, `""`, whitespace only, length 1, nominal name, length 30, raw length 32 that trims to 30, length 31 |
| Relationship between names | pair of valid names                        | names may be different or equal                      | `"Alice"` / `"Bob"` and `"Alex"` / `"Alex"`                                                                 |
| Player assignments         | derived game state                         | Player 1 is White; Player 2 is Black                 | both players and both colors                                                                                |
| Current player             | derived game state                         | the White player                                     | the same object returned by `getWhitePlayer()`                                                              |
| Board                      | derived game state                         | a complete standard starting board                   | all starting rows, 32 pieces, and the empty middle rows                                                     |
| Multiple games             | object state                               | each game owns independent players and board state   | two separately constructed games                                                                            |

The name rules are enforced by `Player`: surrounding whitespace is removed before validation, the trimmed 
length must be between 1 and 30, and internal whitespace is preserved.

The two name inputs are tested independently. In each invalid test, the other name remains nominal and valid. 
This proves that neither constructor argument is ignored or incorrectly substituted for the other.

A `null` name produces `NullPointerException` with message `"name must not be null"`. A blank name produces 
`IllegalArgumentException` with message `"name must not be blank"`. A trimmed name longer than 30 characters 
produces `IllegalArgumentException` with message `"name must not exceed 30 characters"`.

The requirements do not require the two players to have different names. Therefore, two equal valid names 
are accepted, but the game must still create two distinct `Player` objects with different colors.

The constructor signature requires exactly two names at compile time, so calling it with one or three 
arguments is not a meaningful runtime test.

Movement, capture, selection, check, checkmate, stalemate, castling, en passant and promotion belong to 
later features and are outside this BVA.

## Step 4: Test cases

All tests will be in `src/test/java/domain/GameTest.java`.

### Methods under test: `Game(String player1Name, String player2Name)`,`getWhitePlayer()`, `getBlackPlayer()`, `getCurrentPlayer()`

| ID   | State / Input                                                       | Expected output                                                                                                                                  | Test method                                                                        | Implemented?       |
|------|---------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------|--------------------|
| TC1  | construct with `"Alice"`, `"Bob"`                                   | White player is `"Alice"` with `WHITE`; Black player is `"Bob"` with `BLACK`; `getCurrentPlayer()` returns the same object as `getWhitePlayer()` | `constructor_distinctValidNames_assignsColorsAndWhiteStarts`                       | :white_check_mark: |
| TC2  | Player 1 name `"A"`; Player 2 name `"Bob"`                          | White player's stored name is `"A"`                                                                                                              | `constructor_singleCharacterPlayer1Name_storesName`                                | :white_check_mark: |
| TC3  | Player 1 name `"Alice"`; Player 2 name `"B"`                        | Black player's stored name is `"B"`                                                                                                              | `constructor_singleCharacterPlayer2Name_storesName`                                | :white_check_mark: |
| TC4  | Player 1 name `"A".repeat(30)`; Player 2 name `"Bob"`               | White player's stored name contains all 30 characters                                                                                            | `constructor_thirtyCharacterPlayer1Name_storesName`                                | :white_check_mark: |
| TC5  | Player 1 name `"Alice"`; Player 2 name `"B".repeat(30)`             | Black player's stored name contains all 30 characters                                                                                            | `constructor_thirtyCharacterPlayer2Name_storesName`                                | :white_check_mark: |
| TC6  | Player 1 name `" " + "A".repeat(30) + " "`; Player 2 name `"Bob"`   | Construction succeeds and White player's stored name is the trimmed 30-character name                                                            | `constructor_paddedThirtyCharacterPlayer1Name_trimsBeforeValidation`               | :white_check_mark: |
| TC7  | Player 1 name `"Alice"`; Player 2 name `" " + "B".repeat(30) + " "` | Construction succeeds and Black player's stored name is the trimmed 30-character name                                                            | `constructor_paddedThirtyCharacterPlayer2Name_trimsBeforeValidation`               | :white_check_mark: |
| TC8  | Player 1 name `"A".repeat(31)`; Player 2 name `"Bob"`               | `IllegalArgumentException`: `"name must not exceed 30 characters"`                                                                               | `constructor_player1NameLongerThanThirtyCharacters_throwsIllegalArgumentException` | :white_check_mark: |
| TC9  | Player 1 name `"Alice"`; Player 2 name `"B".repeat(31)`             | `IllegalArgumentException`: `"name must not exceed 30 characters"`                                                                               | `constructor_player2NameLongerThanThirtyCharacters_throwsIllegalArgumentException` | :white_check_mark: |
| TC10 | Player 1 name `""`; Player 2 name `"Bob"`                           | `IllegalArgumentException`: `"name must not be blank"`                                                                                           | `constructor_emptyPlayer1Name_throwsIllegalArgumentException`                      | :white_check_mark: |
| TC11 | Player 1 name `"Alice"`; Player 2 name `""`                         | `IllegalArgumentException`: `"name must not be blank"`                                                                                           | `constructor_emptyPlayer2Name_throwsIllegalArgumentException`                      | :white_check_mark: |
| TC12 | Player 1 name `" \t\n "`; Player 2 name `"Bob"`                     | `IllegalArgumentException`: `"name must not be blank"`                                                                                           | `constructor_whitespaceOnlyPlayer1Name_throwsIllegalArgumentException`             | :white_check_mark: |
| TC13 | Player 1 name `"Alice"`; Player 2 name `" \t\n "`                   | `IllegalArgumentException`: `"name must not be blank"`                                                                                           | `constructor_whitespaceOnlyPlayer2Name_throwsIllegalArgumentException`             | :white_check_mark: |
| TC14 | Player 1 name `null`; Player 2 name `"Bob"`                         | `NullPointerException`: `"name must not be null"`                                                                                                | `constructor_nullPlayer1Name_throwsNullPointerException`                           | :white_check_mark: |
| TC15 | Player 1 name `"Alice"`; Player 2 name `null`                       | `NullPointerException`: `"name must not be null"`                                                                                                | `constructor_nullPlayer2Name_throwsNullPointerException`                           | :white_check_mark: |
| TC16 | construct with `"Alex"`, `"Alex"`                                   | Construction succeeds; two distinct `Player` objects are created with the same name but colors `WHITE` and `BLACK`                               | `constructor_sameNames_createsDistinctPlayers`                                     | :white_check_mark: |

### Method under test: `getBoard()`

| ID   | State / Input                         | Expected output                                                                                                                                                | Test method                             | Implemented?       |
|------|---------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------|--------------------|
| TC17 | construct a new game with valid names | `getBoard()` returns a standard board: row 0 Black back rank, row 1 Black pawns, rows 2–5 empty, row 6 White pawns, row 7 White back rank, and 32 pieces total | `getBoard_newGame_returnsStandardBoard` | :white_check_mark: |

### State independence

| ID   | State / Input                                                                  | Expected output                                                                                        | Test method                                    | Implemented?       |
|------|--------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------|------------------------------------------------|--------------------|
| TC18 | construct two games; alter an initially empty square on the first game's board | the games have distinct player and board objects; the second game's corresponding square remains empty | `constructor_twoGames_createsIndependentState` | :white_check_mark: |