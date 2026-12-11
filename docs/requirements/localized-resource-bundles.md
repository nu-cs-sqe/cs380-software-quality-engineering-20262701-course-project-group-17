# Localized Resource Bundles

Issue: [#53 Add localized ResourceBundles](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/53)

## User Story

As a chess player, I want every visible English or Chinese message to come from a complete application resource
bundle, so that the interface does not mix application text with Look-and-Feel defaults.

## Acceptance Criteria

- The application contains the three physical resource files `messages.properties`, `messages_en.properties`, and
  `messages_zh.properties`.
- All three physical files define the same keys. A locale-specific file must not rely on `ResourceBundle` fallback
  to hide a missing key.
- Every value in every physical file is nonempty and contains at least one non-whitespace character.
- The root and English bundles contain the English application text, and the Chinese bundle contains the Chinese
  application text.
- Any new message key is added to all three physical files in the same change.
- MessageFormat placeholder indexes remain compatible between the three bundles.
- Visible application text in `Main`, `WelcomeView`, `MainView`, `GameStatsView`, `SwingGameDialogs`, and
  `PromotionDialog` comes from the injected `ResourceBundle`.
- Resignation and draw confirmation dialogs use bundle values for their title, message, Yes option, and No option.
- Choosing Yes confirms the action. Choosing No or closing the dialog declines it.

## Current Scope and Audit

At the `feature/integrate-swingui` baseline, each physical bundle has 43 matching keys and no blank values. The key
parity test already reads the physical files directly. This PR adds the missing direct nonblank-value coverage and
localizes the confirmation option labels.

| UI area | Visible text source | #53 action |
|---------|---------------------|------------|
| `Main` frame | `welcome.title` | No change |
| `WelcomeView` | Injected bundle | No change |
| `MainView` actions | Injected bundle | No change |
| `GameStatsView` | Injected bundle | No change |
| `PromotionDialog` | Injected bundle, including its choices | No change |
| `SwingGameDialogs` | Bundle title/body, Swing Look-and-Feel Yes/No labels | Localize Yes/No labels |
| `BoardView` | Language-independent Unicode chess graphics | No change |

Component names, internal identifiers, exception/debug messages, empty placeholder labels, class names, and Unicode
chess-piece graphics are not user-facing language strings and do not require resource keys.

## Out of Scope

PR [#77](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/77)
and Kris's follow-up own `Languages`, English default selection, unsupported-locale fallback, the welcome-screen
selector, `Main` wiring, runtime switching, and locale propagation between screens. This PR does not create a loader,
selector, language state, or a second language-selection requirements document.
