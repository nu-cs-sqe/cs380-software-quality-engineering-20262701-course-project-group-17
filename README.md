![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/actions/workflows/main.yml/badge.svg)

# Chess (CS 380 Group 17)

A two-player desktop chess game with a Java Swing GUI.

## Contributors
- Ziqian Kris Ni
- Max Zeng
- Cindy Jiang

## Dependencies
- JDK 11
- Gradle 8.10 (wrapper included)
- JUnit 5.10, EasyMock 5.4
- Java Swing
- Checkstyle 10.12, SpotBugs 4.8, JaCoCo 0.8.11, PIT 1.15

## Commands
| What | Command |
|------|---------|
| Run the game | `./gradlew run` |
| Tests, Checkstyle, SpotBugs, and the 100% coverage gate | `./gradlew check` |
| Mutation testing | `./gradlew pitest` |

Reports: `build/reports/tests`, `build/reports/jacoco`, `build/reports/checkstyle`, `build/reports/spotbugs`, `build/reports/pitest`.

## Documentation
- Rules: [docs/requirements/game-rules.md](docs/requirements/game-rules.md)
- Feature requirements: [docs/requirements](docs/requirements)
- Design: [docs/design](docs/design)
- BVA: [docs/bva](docs/bva)
- Coding standard: [docs/coding-standard.md](docs/coding-standard.md)
- Weekly reports: [docs/weekly-reports.md](docs/weekly-reports.md)

## Exceptions
### Code Coverage
`ui.*` (View classes and `Main`) and enums are excluded, as the rubric allows.
### Mutation Testing
`ui.*` and enums are excluded. No equivalent mutants so far.
### Static Analysis
SpotBugs checks all main and test code. `config/spotbugs/exclude.xml` has one exclusion:
- `EI_EXPOSE_REP` on `domain.Game.getBoard()`. Once `Board` gained `movePiece`, SpotBugs treats it as mutable and flags returning it. `Game` shares its one live board on purpose, so moves made during the game show up on the board the UI draws. Returning a copy would hide every move.
### Others
- BoardView TC6 TDD verification exception. The RED test was committed
  before implementation, but the GREEN implementation was committed before
  the functional test and full quality gates were rerun. The TC6 test later
  passed; Checkstyle found only an `@CsvSource` indentation issue, which was
  corrected in commit `e5530c2`. Following an email exchange with Prof. Yiji
  on December 7, 2026, the instructor granted an exception and confirmed
  that the feature did not need to be redone.
- WelcomeView TC12 TDD verification issue. The RED test was committed
  before the null-message check. The same test method was then added a
  second time, so the test suite failed to compile when commit `e211c28`
  was pushed as GREEN on December 4, 2026. Commit `671b24a` removed the
  duplicate and kept the original TC12 test. A JDK 11 rerun on the
  corrected commit passed all 184 tests.
