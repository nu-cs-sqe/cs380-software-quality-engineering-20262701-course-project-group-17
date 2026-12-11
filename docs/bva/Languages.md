# BVA: `language.Languages`

`Languages` is the one list of languages the application supports. It picks the default, matches a requested locale to a supported one, loads that language's messages and gives each language's own name for the selector. Its public methods are `Languages(List<Locale>)`, `standard()`, `getSupported()`, `getDefault()`, `resolve(Locale)`, `messagesFor(Locale)` and `displayName(Locale)`.

The behavior comes from [docs/requirements/language-selection.md](../requirements/language-selection.md), issues [#52](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52) and [#54](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54). The tests load the real bundle files, so they also check that the files exist.

`standard()` reads the list from `src/main/resources/languages.txt`, one language tag per line (`en`, `zh`). Adding a language means adding its `messages_xx.properties` file and one line to `languages.txt`, with no code change. The package-private `fromResource(String)` reads any such list, so tests can use their own list files from `src/test/resources`.

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `supported` in the constructor | `List<Locale>` | 1 to many locales; not `null` | `null`, an empty list (0), one locale (1), two locales (the standard list) |
| `locale` in `resolve`, `messagesFor` and `displayName` | `Locale` reference | any locale; not `null` | English, Chinese, `zh_CN` (same language, with a region), French (not supported), `Locale.ROOT` (no language), `null` |
| The computer's own locale | JVM default `Locale` | any | Chinese, while asking for an unsupported language |
| The language list file in `fromResource` | classpath resource, one tag per line | 1 to many tags; blank lines ignored; must exist | a missing file, an empty file (0 tags), the real `languages.txt` (2 tags), a test list with a blank line and French added (3 tags) |

An empty list, or an empty list file, has no default, so it is rejected. A missing list file throws `IllegalStateException` with the file's name. A null argument throws `NullPointerException` with a message that names the argument.

## Step 4: Test cases
All tests will be in `src/test/java/language/LanguagesTest.java`.

### Methods under test: `standard()`, `Languages(List<Locale> supported)`, `getSupported()`, `getDefault()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | `standard()` | `getDefault()` is English and `getSupported()` includes Chinese, whatever else `languages.txt` adds | `standard_configuredLanguages_englishIsTheDefaultAndChineseIsListed` | :white_check_mark: |
| TC20 | `standard()`; every locale in `languages.txt` | each loads its own `messages_xx` bundle, so a line without a bundle fails | `standard_everyConfiguredLanguage_hasItsOwnMessagesBundle` | :white_check_mark: |
| TC2 | construct with `null` | `NullPointerException`: "supported must not be null" | `constructor_nullList_throwsNullPointerException` | :white_check_mark: |
| TC3 | construct with an empty list | `IllegalArgumentException`: "supported must contain at least one locale" | `constructor_emptyList_throwsIllegalArgumentException` | :white_check_mark: |
| TC4 | construct with [Chinese] | `getSupported()` is [Chinese] and `getDefault()` is Chinese | `constructor_oneLocale_isTheDefault` | :white_check_mark: |
| TC5 | construct with a list, then add French to that list | `getSupported()` is still the original list, and adding to it throws `UnsupportedOperationException` | `getSupported_afterChangingSourceList_isUnchangedAndReadOnly` | :white_check_mark: |

### Method under test: `fromResource(String name)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC17 | a list file with `en`, `zh`, a blank line, then `fr` | `getSupported()` is [English, Chinese, French]: a new language needs only a new line | `fromResource_listWithANewLanguage_supportsItInFileOrder` | :white_check_mark: |
| TC18 | an empty list file | `IllegalArgumentException`: "supported must contain at least one locale" | `fromResource_emptyList_throwsIllegalArgumentException` | :white_check_mark: |
| TC19 | a list file that does not exist | `IllegalStateException`: "language list not found: /no-such-list.txt" | `fromResource_missingList_throwsIllegalStateException` | :white_check_mark: |

TC1 and TC20 cover the real `languages.txt` through `standard()`. TC6-TC16 use a fixed [English, Chinese] list instead, so French stays unsupported when a team member adds a language. The welcome-screen selector test lists whatever `languages.txt` holds.

### Method under test: `resolve(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC6 | fixed [English, Chinese] list; English | English | `resolve_supportedLocale_returnsIt` | :white_check_mark: |
| TC7 | fixed [English, Chinese] list; Chinese | Chinese | `resolve_secondSupportedLocale_returnsIt` | :white_check_mark: |
| TC8 | fixed [English, Chinese] list; `zh_CN` | Chinese | `resolve_sameLanguageWithRegion_returnsSupportedLocale` | :white_check_mark: |
| TC9 | fixed [English, Chinese] list; French | English | `resolve_unsupportedLocale_fallsBackToDefault` | :white_check_mark: |
| TC10 | fixed [English, Chinese] list; `Locale.ROOT` | English | `resolve_rootLocale_fallsBackToDefault` | :white_check_mark: |
| TC11 | fixed [English, Chinese] list; `null` | `NullPointerException`: "locale must not be null" | `resolve_nullLocale_throwsNullPointerException` | :white_check_mark: |

### Method under test: `messagesFor(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC12 | fixed [English, Chinese] list; English | a bundle whose `welcome.title` is "Chess" | `messagesFor_english_loadsEnglishMessages` | :white_check_mark: |
| TC13 | fixed [English, Chinese] list; Chinese | a bundle whose `welcome.title` is "国际象棋" | `messagesFor_chinese_loadsChineseMessages` | :white_check_mark: |
| TC14 | fixed [English, Chinese] list; French, while the computer's own locale is Chinese | a bundle whose `welcome.title` is "Chess" | `messagesFor_unsupportedLocaleOnChineseComputer_loadsEnglishMessages` | :white_check_mark: |

### Method under test: `displayName(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC15 | fixed [English, Chinese] list; English and Chinese | "English" and "中文" | `displayName_supportedLocales_namesEachInItsOwnLanguage` | :white_check_mark: |
| TC16 | fixed [English, Chinese] list; French | "English", the default's name | `displayName_unsupportedLocale_namesTheDefault` | :white_check_mark: |
