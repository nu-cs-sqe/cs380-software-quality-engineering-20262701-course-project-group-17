# BVA: `language.Languages`

`Languages` is the one list of languages the application supports. It picks the default, matches a requested locale to a supported one, loads that language's messages and gives each language's own name for the selector. Its public methods are `Languages(List<Locale>)`, `standard()`, `getSupported()`, `getDefault()`, `resolve(Locale)`, `messagesFor(Locale)` and `displayName(Locale)`.

The behavior comes from [docs/requirements/language-selection.md](../requirements/language-selection.md), issues [#52](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52) and [#54](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54). The tests load the real bundle files, so they also check that the files exist.

## Steps 1-3: Input analysis
| Input | Kind | Valid range | Values tested |
|-------|------|-------------|---------------|
| `supported` in the constructor | `List<Locale>` | 1 to many locales; not `null` | `null`, an empty list (0), one locale (1), two locales (the standard list) |
| `locale` in `resolve`, `messagesFor` and `displayName` | `Locale` reference | any locale; not `null` | English, Chinese, `zh_CN` (same language, with a region), French (not supported), `Locale.ROOT` (no language), `null` |
| The computer's own locale | JVM default `Locale` | any | Chinese, while asking for an unsupported language |

An empty list has no default, so it is rejected. A null argument throws `NullPointerException` with a message that names the argument.

## Step 4: Test cases
All tests will be in `src/test/java/language/LanguagesTest.java`.

### Methods under test: `standard()`, `Languages(List<Locale> supported)`, `getSupported()`, `getDefault()`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC1 | `standard()` | `getSupported()` is [English, Chinese] and `getDefault()` is English | `standard_supportedLanguages_englishFirstThenChinese` | :white_check_mark: |
| TC2 | construct with `null` | `NullPointerException`: "supported must not be null" | `constructor_nullList_throwsNullPointerException` | :white_check_mark: |
| TC3 | construct with an empty list | `IllegalArgumentException`: "supported must contain at least one locale" | `constructor_emptyList_throwsIllegalArgumentException` | :white_check_mark: |
| TC4 | construct with [Chinese] | `getSupported()` is [Chinese] and `getDefault()` is Chinese | `constructor_oneLocale_isTheDefault` | :white_check_mark: |
| TC5 | construct with a list, then add French to that list | `getSupported()` is still the original list, and adding to it throws `UnsupportedOperationException` | `getSupported_afterChangingSourceList_isUnchangedAndReadOnly` | :white_check_mark: |

### Method under test: `resolve(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC6 | standard list; English | English | `resolve_supportedLocale_returnsIt` | :white_check_mark: |
| TC7 | standard list; Chinese | Chinese | `resolve_secondSupportedLocale_returnsIt` | :white_check_mark: |
| TC8 | standard list; `zh_CN` | Chinese | `resolve_sameLanguageWithRegion_returnsSupportedLocale` | :white_check_mark: |
| TC9 | standard list; French | English | `resolve_unsupportedLocale_fallsBackToDefault` | :white_check_mark: |
| TC10 | standard list; `Locale.ROOT` | English | `resolve_rootLocale_fallsBackToDefault` | :white_check_mark: |
| TC11 | standard list; `null` | `NullPointerException`: "locale must not be null" | `resolve_nullLocale_throwsNullPointerException` | :white_check_mark: |

### Method under test: `messagesFor(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC12 | standard list; English | a bundle whose `welcome.title` is "Chess" | `messagesFor_english_loadsEnglishMessages` | :white_check_mark: |
| TC13 | standard list; Chinese | a bundle whose `welcome.title` is "国际象棋" | `messagesFor_chinese_loadsChineseMessages` | :white_check_mark: |
| TC14 | standard list; French, while the computer's own locale is Chinese | a bundle whose `welcome.title` is "Chess" | `messagesFor_unsupportedLocaleOnChineseComputer_loadsEnglishMessages` | :white_check_mark: |

### Method under test: `displayName(Locale locale)`
| ID | State / Input | Expected output | Test method | Implemented? |
|----|---------------|-----------------|-------------|--------------|
| TC15 | standard list; English and Chinese | "English" and "中文" | `displayName_supportedLocales_namesEachInItsOwnLanguage` | :white_check_mark: |
| TC16 | standard list; French | "English", the default's name | `displayName_unsupportedLocale_namesTheDefault` | :white_check_mark: |
