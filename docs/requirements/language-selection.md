# Language Selection

Issues: [#52 feature: select the UI language](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52), [#54 task: add a language selector](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54)

## User Story

As a player, I want to pick the language before the game starts, so that I can use the interface in the language I understand best.

## Definitions

- A supported language is a `Locale` in the list kept by `language.Languages`, which reads it from `src/main/resources/languages.txt`. Today that list is English, then Chinese.
- The default language is the first one in the list, so English.
- Each supported language has its own `messages_xx.properties` file. That file says what the language is called in that language, under `language.name` (for example "English" and "中文").
- A requested locale matches a supported one when they share a language code. The region doesn't matter, so `zh_CN` matches Chinese.

## Acceptance Criteria

- The welcome screen has a language selector that lists every supported language by its own name.
- English is selected when the welcome screen opens.
- Choosing a language changes the welcome screen's text right away, including a name error that is already showing.
- Starting a game hands the chosen messages to whatever opens the next screen, so every later screen uses the same language.
- A locale that isn't supported falls back to English. It never falls back to the computer's own language.
- The list of languages lives in one place. Adding a language means adding one `messages_xx.properties` file and one line to `languages.txt`, with no change to any code.
- The existing `WelcomeView(ResourceBundle, Consumer<Game>)` constructor keeps working unchanged, without a selector.

## Use Case: Choose a Language

### Actor

A player on the welcome screen.

### Preconditions

- The application has opened the welcome screen with the supported languages.

### Main Flow

1. The welcome screen opens in English, with English selected.
2. The player picks Chinese from the language selector.
3. The title, both name labels, the language label and the start button change to Chinese.
4. The player enters both names and presses the start button.
5. The welcome screen passes the new game and the Chinese messages to the next screen.

### Alternate Flow: Invalid Name

1. At step 4 a name is blank or too long, so the error message is shown in the chosen language.
2. If the player then switches language, the error message changes language too.

## Out of Scope

- Switching language in the middle of a game. The language is chosen once, before the game starts.
