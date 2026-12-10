# BVA: Localized Messages

The requirements are in
[localized-resource-bundles.md](../requirements/localized-resource-bundles.md). Resource-file tests are in
`src/test/java/ui/MessagesTest.java`; confirmation-dialog tests will be in
`src/test/java/ui/SwingGameDialogsTest.java`.

## Steps 1-3: Input Analysis

| Input | Kind | Values tested |
|-------|------|---------------|
| Physical resource file | finite set | root, English, Simplified Chinese |
| Resource value | partition | nonblank, empty, whitespace-only |
| Confirmation kind | finite set | resignation, draw |
| Confirmation result | finite set | Yes, No, closed window |
| Locale text | finite set | English, Simplified Chinese |

The resource tests load each physical properties file directly, rather than resolving keys through
`ResourceBundle`, so fallback cannot hide a missing or blank locale-specific entry.

## Step 4: Test Cases

| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | Load the root, English, and Chinese physical properties files | All three key sets are equal | `resourceFiles_allLocales_defineSameKeys` | :white_check_mark: |
| TC2 | Inspect every value in all three physical properties files | No value is empty or whitespace-only | `resourceFiles_allLocales_defineOnlyNonBlankValues` | :white_check_mark: |
| TC3 | Inspect the confirmation-option entries in all three physical files | Root and English explicitly define `Yes`/`No`; Chinese explicitly defines `是`/`否` | `resourceFiles_allLocales_defineLocalizedConfirmationOptions` | :white_check_mark: |
| TC4 | Ask for resignation with the English bundle; the controlled dialog returns Yes | The dialog receives the localized title, message, `Yes`/`No` options, and the method returns `true` | `confirmResignation_englishBundle_passesLocalizedPromptAndConfirmsYes` | :white_check_mark: |
| TC5 | Ask to accept a draw with the Chinese bundle; the controlled dialog returns No | The dialog receives the localized title, message, `是`/`否` options, and the method returns `false` | `acceptDraw_chineseBundle_passesLocalizedPromptAndDeclinesNo` | :white_check_mark: |
| TC6 | Either confirmation dialog is closed without choosing an option | The method returns `false` | `confirmResignation_dialogClosed_returnsFalse` | :white_check_mark: |
