# Week 3 (10/12/2026-10/18/2026)
**Planning and Progress Tracking**:
1. [done] All: Form team, choose the Chess (Basic) option, accept the GitHub Classroom repository
2. [done] Kris: Initial repository setup and README

# Week 4 (10/19/2026-10/25/2026)
## Part 1. Planning
**Planning date**: 11/20/2026 (we started the Week 4 items late and are catching up now)

**Attendees**: Kris, Max, Cindy

**Decisions**
- We're building the GUI in Java Swing. The instructor's Swing example is our reference, but we're writing our own version rather than copying it.
- This week's feature is the Game Setup Phase. The user story, acceptance criteria, and use case are in [requirements/game-setup.md](requirements/game-setup.md), and the design is in [design/README.md](design/README.md).
- We're turning the quality gates on from the first day: CI on every push and pull request, Checkstyle based on *Clean Code*, and 100% branch coverage and mutation score for the `domain` package.
- Each class goes through the same steps: write the BVA, open a draft PR, do TDD with red and green commits, mark the PR ready for review, get one approval, and merge.

**Plan**
1. Max: GitHub Actions workflow and build badge
2. Kris: Checkstyle, JaCoCo, and PIT quality gates, plus the team coding standard ([PR #5](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/5))
3. Kris: Merge the two CI workflows into one that also runs PIT ([PR #7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/7))
4. Cindy: User story, acceptance criteria, and use case for Game Setup ([PR #6](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/6))
5. Kris: Design doc and chess rules summary; create the Project Board items ([PR #8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/8))
6. All: Turn on branch protection for `main` (one approval and passing CI) and meet with the instructor
7. Kris: `Position`: BVA + TDD ([PR #9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9), [PR #14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14))
8. Kris: `Piece`, `PieceType`, `PieceColor`: BVA + TDD ([PR #10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10), [PR #15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15))
9. Max: `Board` + `Board.createStandard()`: BVA + TDD ([PR #11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/11), [PR #13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13))
10. Cindy: `Player` + `Game`: BVA + TDD ([PR #12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/12) so far)
11. Cindy: Swing UI (Welcome screen with name validation, board view, game stats view) wired to `Game` (no PR yet)
12. All: Review each other's PRs within 24 hours

## Part 2. Progress Tracking
**Evaluation date**: 11/23/2026

1. [done] Max: GitHub Actions workflow and build badge (committed directly to `main` before branch protection was set up)
2. [done] Kris: Quality gates and coding standard ([PR #5](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/5))
3. [done] Kris: Single CI workflow with PIT ([PR #7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/7))
4. [done] Cindy: Game Setup requirements ([PR #6](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/6))
5. [done] Kris: Design doc and chess rules summary ([PR #8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/8))
6. [in progress] All: Branch protection, project board, and instructor meeting
7. [done] Kris: `Position`, BVA ([PR #9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9)) and TDD ([PR #14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14))
8. [done] Kris: `Piece`, BVA ([PR #10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10)) and TDD ([PR #15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15))
9. [done] Max: `Board` and `Board.createStandard()`, BVA ([PR #11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/11)) and TDD ([PR #13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)). Max added placeholder `Position` and `Piece` classes with the agreed signatures so `Board` didn't have to wait for Kris's branches.
10. [in progress] Cindy: `Player` BVA done ([PR #12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/12)); `Player` TDD and `Game` not started
11. [not started] Cindy: Swing UI

**Retrospective**: We started the Week 4 work late, so most of it happened in the last few days. The quality gates paid off early. CI ran Checkstyle, 100% coverage, and PIT on every PR, and reviewers caught real gaps in the BVA files, like a missing self-reference case for `equals` and a test where row and col were equal and couldn't catch a swap. Max's placeholder classes worked well, because they let `Board` go through TDD without waiting on `Position` and `Piece`. Next week we want to start each class as soon as the plan is set instead of near the deadline, review PRs within a day, and get `Player`, `Game`, and the UI moving earlier, since they sit at the end of the dependency chain.

## Part 3. Individual Progress
### Kris
- PRs created: [#5](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/5), [#7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/7), [#8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/8), [#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9), [#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10), [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15), [#16](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/16)
- PRs merged: [#5](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/5), [#7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/7), [#8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/8), [#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9), [#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10), [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15)
- PRs reviewed: [#13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)

### Max
- PRs created: [#11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/11), [#13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)
- PRs merged: [#11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/11), [#13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)
- PRs reviewed: [#5](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/5), [#6](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/6), [#7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/7), [#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9), [#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10), [#12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/12), [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15), [#16](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/16)

### Cindy
- PRs created: [#6](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/6), [#12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/12)
- PRs merged: [#6](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/6), [#12](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/12)
- PRs reviewed: [#8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/8), [#9](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/9), [#10](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/10), [#11](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/11)

# Week 5 (10/26/2026-11/01/2026)
**Planning and Progress Tracking**:
1. [done] Kris: Create the repository and the first README (initial commit on 11/01)
2. [not started] All: Week 4 items (design, quality gates, and the first domain classes). We carried these over and started them on 11/20. See Week 4.

**Retrospective**: We set up the repository but didn't start the project work itself. This is where we fell behind.

# Week 6 (11/02/2026-11/08/2026)
**Planning and Progress Tracking**:
1. [done] Max: GitHub Actions workflow for the Gradle build, plus the build badge in the README (11/03)
2. [not started] All: Week 4 items, still carried over

**Instructor code review**: There wasn't much production code on `main` yet.

**Retrospective**: CI was in place, but there was still no code for it to check.

# Week 7 (11/09/2026-11/15/2026)
**Planning and Progress Tracking**:
1. [not started] All: Week 4 items, still carried over

**Instructor code review**: There still wasn't much production code on `main`.

**Retrospective**: We lost another week. We started the Week 4 items the following week.

# Week 8 (11/16/2026-11/22/2026)
**Planning and Progress Tracking**:
1. [done] All: The Week 4 items. The plan, progress, retrospective, and individual progress for this week are in the Week 4 section above, because that's the work we did this week.

# Week 9 (11/23/2026-11/29/2026)
## Part 1. Planning
**Planning date**: 11/24/2026

**Decisions**
- Every feature in the Chess (Basic) option has a card on the project board and a GitHub issue. Each card has a user story, acceptance criteria, its dependencies, and the shared definition of done.
- Movement rules sit behind the `LegalMoves` interface. That way Max's selection and turn logic can be tested with an EasyMock mock while the real rules are built in parallel.
- Each feature gets its own branch and PR. When one feature builds on another, the PR says which one it builds on, so we know the merge order.

**Plan**
1. Kris: Add SpotBugs to the build and CI ([PR #18](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/18))
2. Kris: Write the user stories and acceptance criteria for every feature on the project board ([#19](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/19) to [#29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/29))
3. Kris: Pawn, knight, bishop, rook, queen, and king movement, then en passant and promotion: BVA + TDD ([#19](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/19) to [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/24))
4. Max: Select a piece: BVA + TDD ([#25](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/25))
5. Max: Move a piece and switch turns: BVA + TDD ([#26](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/26))
6. Cindy: `Player` TDD, then the `Game` BVA
7. All: Review each other's PRs within 24 hours

## Part 2. Progress Tracking
**Evaluation date**: 11/29/2026

1. [done] Kris: SpotBugs at max effort in `check` and CI, with an exclude filter that has to be explained in the README ([PR #18](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/18))
2. [done] Kris: 11 feature issues with user stories and acceptance criteria on the project board
3. [in review] Kris: Movement rules, one PR per feature: knight ([PR #35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/35)), king ([PR #34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/34)), bishop, rook, and queen ([PR #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/33)), pawn ([PR #32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/32)), `PieceMoves` ([PR #31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31)), en passant ([PR #36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/36)), and promotion ([PR #37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37)). Each one passes `build pitest` with 100% coverage and mutation score.
4. [in review] Max: Select a piece ([PR #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/30))
5. [in review] Max: Move a piece and switch turns ([PR #38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/38))
6. [not started] Cindy: `Player` TDD and the `Game` BVA

**Retrospective**: We did more this week than in any week before. The board cards worked well, because each PR could point at the acceptance criteria it covers, and the `LegalMoves` interface let Max work without waiting for the movement rules. On the other hand, almost nothing got reviewed or merged. Ten PRs were still open at the end of the week, and the movement PRs were stacked, so each one also showed the previous one's commits. Next week we want to review within a day and merge in order as soon as a PR is approved.

## Part 3. Individual Progress
### Kris
- PRs created: [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15), [#16](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/16), [#18](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/18), [#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31), [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/32), [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/33), [#34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/34), [#35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/35), [#36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/36), [#37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37)
- PRs merged: [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15), [#18](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/18)
- PRs reviewed: [#13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)

### Max
- PRs created: [#30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/30), [#38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/38)
- PRs merged: [#13](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/13)
- PRs reviewed: [#14](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/14), [#15](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/15), [#16](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/16), [#18](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/18)

### Cindy
- PRs created: none
- PRs merged: none
- PRs reviewed: none

# Week 10 (11/30/2026-12/06/2026)
## Part 1. Planning
**Planning date**: 12/03/2026

**Decisions**
- Cindy split the rest of Game Setup into smaller issues: `Player` TDD, the `Game` BVA, `Game` TDD, and one issue per Swing view ([#39](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/39) to [#47](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/47)). She also opened issues for check, checkmate, stalemate, castling, and language selection ([#48](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48) to [#54](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54)).
- Max's resign and draw feature is our second way to end a game.
- Every user-facing string goes through `ResourceBundle` from the start, so language selection doesn't mean rewriting the views later.

**Plan**
1. Max: Merge select and move, then capture ([#27](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/27)), resign or draw ([#28](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/28)), and end the game ([#29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/29))
2. Cindy: `Player` TDD, the `Game` BVA, and `Game` TDD ([#39](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/39) to [#42](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/42))
3. Cindy: `WelcomeView` with name validation and English and Chinese bundles ([#44](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/44))
4. Kris: Get the movement PRs reviewed and merged; review Max's and Cindy's PRs
5. All: Meet the instructor's Week 10 code review with no Clean Code violations

## Part 2. Progress Tracking
**Evaluation date**: 12/06/2026

1. [done] Max: Select a piece ([PR #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/30)), move a piece and switch turns ([PR #38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/38)), capture ([PR #57](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/57)), and resign or draw ([PR #59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/59)), all merged
2. [in review] Max: End the game, which blocks moves once the game is over ([PR #60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60)). Approved.
3. [done] Cindy: `Player` TDD ([PR #55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/55)), the `Game` BVA ([PR #56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/56)), and `Game` TDD ([PR #58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/58))
4. [in review] Cindy: `WelcomeView` ([PR #61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61))
5. [in review] Kris: All seven movement PRs approved ([PR #31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31) to [PR #37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37)). They wait on a merge because branch protection needs each branch to be up to date with `main`.
6. [done] All: The instructor's Week 10 review read every line of production code on `main` and found no violations.
7. [in progress] Cindy started `BoardView` and implemented and tested the initial 8×8 grid ([#45](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/45)).

**Retrospective**: This was our best week for getting work merged. Splitting Game Setup into small issues helped Cindy ship three TDD PRs in one day, and Max landed four features. What didn't go well: three PRs were merged before a teammate approved them on GitHub, and the movement PRs were approved but couldn't merge until each branch was updated with `main`. Next week we want every PR to have a review on GitHub before it merges, and to merge stacked PRs one at a time, as soon as each is approved.

## Part 3. Individual Progress
### Kris
- PRs created: none
- PRs merged: none
- PRs reviewed: [#59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/59), [#60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60)

### Max
- PRs created: [#57](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/57), [#59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/59), [#60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60)
- PRs merged: [#30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/30), [#38](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/38), [#57](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/57), [#59](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/59)
- PRs reviewed: [#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31), [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/32), [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/33), [#34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/34), [#35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/35), [#36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/36), [#37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37), [#55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/55), [#56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/56), [#58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/58)

### Cindy
- PRs created: [#55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/55), [#56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/56), [#58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/58), [#61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61)
- PRs merged: [#55](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/55), [#56](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/56), [#58](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/58)
- PRs reviewed: none

# Week 11 (12/07/2026-12/13/2026)
## Part 1. Planning
**Planning date**: 12/07/2026

**Priorities**
- The remaining features, in order: wire the real movement rules into `Turn`, then check, then checkmate, stalemate, and castling, then the game screen and language selection.
- Checkmate is our top priority, then language selection. Castling and stalemate come after those.
- One class owns whose turn it is, so `Game` and `Turn` can't disagree.

**Plan**
1. Kris: Merge the movement PRs in order ([PR #35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/35), [PR #34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/34), [PR #33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/33), [PR #32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/32), [PR #31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31), [PR #36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/36), [PR #37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37))
2. Kris: Use `PieceMoves` as the `LegalMoves` in `Turn`, with an integration test that plays real moves
3. Kris: Check ([#48](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/48)), so a move that leaves your own king in check isn't offered
4. Kris: Run en passant and promotion during play, including the promotion choice
5. Max: Merge end game ([PR #60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60)), have `Game` own `Turn`, and castling ([#51](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/51))
6. Max: `GameStatsView` with captured pieces, the resign and draw buttons, and the game-over screen ([#46](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/46))
7. Cindy: `WelcomeView` ([PR #61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61)) and `BoardView` ([PR #62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/62))
8. Cindy: Checkmate ([#49](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/49)) and stalemate ([#50](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/50)), once check is merged
9. Cindy: Language selection and the bundle key test ([#52](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52) to [#54](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54)), then wire the views together in `Main` ([#47](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/47))

## Part 2. Progress Tracking
**Evaluation date**: 12/07/2026 (mid-week)

1. [done] Kris: All seven movement PRs merged; issues [#19](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/19) to [#24](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/24) closed
2. [not started] Kris: `PieceMoves` in `Turn`, check, and en passant and promotion during play
3. [done] Max: End game ([PR #60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60)), merged
4. [done] Max: Reviewed and merged Cindy's checkmate ([PR #70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/70)), Swing UI wiring ([PR #64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64), after two rounds of requested changes), and castling ([PR #75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/75), [PR #76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/76)); approved stalemate ([PR #71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/71)) and `GameStatsView` ([PR #63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63)). Cindy built castling and `GameStatsView`, which were first planned for Max.
5. [done] Max: Added board issues for playing by clicking the board ([#72](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/72)), an end-of-game integration test ([#73](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/73)), and a clean code pass ([#74](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/74)), and updated [#47](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/47), [#52](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/52), and [#54](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/54)
6. [in progress] Max: End-of-game integration test with 9 tests covering checkmate, stalemate, resign, draw, and clicks after the game ends ([#73](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/73)), and a clean code pass ([#74](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/issues/74)). Both branches are green and ready for PRs.
7. [not started] Max: `Game` owning `Turn`

**Cindy's progress update (12/11/2026)**

8. [done] `WelcomeView` ([#61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61)), `BoardView` ([#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/62)), and `GameStatsView` ([#63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63)) landed. The Swing integration ([#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64)) connected board clicks, legal moves, and end-of-game controls.
9. [done] Implemented check detection ([#65](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/65)), checkmate ([#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/70)), and stalemate ([#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/71)).
10. [done] Implemented castling eligibility and rights tracking ([#75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/75)) and integrated castling into play ([#76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/76)).
11. [done] Added English and Chinese confirmation dialog text, including the Yes/No labels, and tests for localized resources ([#78](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/78)).
12. [in progress] Opened a draft README update documenting the WelcomeView TC12 TDD verification issue ([#87](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/87)).

## Part 3. Individual Progress
### Kris
- PRs created: [#66](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/66), [#67](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/67), [#68](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/68), [#69](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/69), [#77](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/77), [#79](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/79), [#80](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/80), [#81](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/81)
- PRs merged: [#31](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/31), [#32](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/32), [#33](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/33), [#34](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/34), [#35](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/35), [#36](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/36), [#37](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/37), [#67](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/67), [#68](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/68), [#69](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/69), [#77](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/77), [#79](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/79), [#80](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/80), [#81](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/81)
- PRs reviewed: [#61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61), [#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/62), [#63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63), [#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64), [#65](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/65), [#78](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/78), [#83](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/83), [#84](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/84), [#85](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/85), [#86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/86)

### Max
- PRs created: [#83](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/83), [#84](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/84), [#85](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/85), [#86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/86), [#88](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/88), [#89](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/89), [#91](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/91), [#92](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/92), [#93](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/93), [#95](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/95)
- PRs merged: [#60](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/60), [#83](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/83), [#84](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/84), [#85](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/85), [#86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/86), [#88](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/88), [#89](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/89), [#91](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/91), [#92](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/92)
- PRs reviewed: [#16](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/16), [#63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63), [#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64), [#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/70), [#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/71), [#75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/75), [#76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/76)

### Cindy
- PRs created: [#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/62), [#63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63), [#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64), [#65](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/65), [#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/70), [#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/71), [#75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/75), [#76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/76), [#78](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/78), [#87](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/87)
- PRs merged: [#61](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/61), [#62](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/62), [#63](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/63), [#64](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/64), [#65](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/65), [#70](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/70), [#71](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/71), [#75](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/75), [#76](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/76), [#78](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/78)
- PRs reviewed: [#67](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/67), [#68](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/68), [#69](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/69), [#77](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/77), [#79](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/79), [#83](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/83), [#85](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/85), [#86](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-17/pull/86)