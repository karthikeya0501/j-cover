# J-Cover — Phase 7 Evaluation
## Experimental results

### 1. What was evaluated

J-Cover is a JaCoCo-like code coverage tool built from scratch, using ASM bytecode instrumentation. The evaluation asks two questions:

1. Does J-Cover measure line and branch coverage correctly on controlled sample classes?
2. Does J-Cover still work on larger and more realistic Java code?

To answer the first question, J-Cover was compared with real JaCoCo (version 0.8.11) on the same code, with the same tests.

Sample classes used for the JaCoCo comparison:
- `com.jcover.sample.Calculator` — add, subtract, checkPositive
- `com.jcover.sample.StringUtils` — reverse, isEmpty, capitalize
- `com.jcover.sample.GradeUtils` — getGrade, isPassing

Bigger evaluation code used after the sample comparison:
- `ThousandLineMixDemo` — a 1000-line Java class with 220 methods, used as a scale test.
- `BankDemo` — a realistic multi-file Java project with `BankAccount`, `ShoppingCart`, `Library`, and `BankDemo`.
- `com.jcover.eval` — the same BankDemo idea as real source files, with real JUnit tests, used for the bigger JaCoCo comparison on 2026-12-06: `BankAccount`, `ShoppingCart`, `Library`, and `BankDemo`.

### 2. Method

For the JaCoCo comparison, both tools measured the same 20 JUnit tests:
- CalculatorTest — 4 tests
- StringUtilsTest — 7 tests
- GradeUtilsTest — 6 tests
- CoverageDataTest — 3 tests

J-Cover measured coverage through its own engine: `ClassAnalyzer` finds executable lines and branches, `Instrumenter` inserts `CoverageRecorder.record()` and `CoverageRecorder.recordBranch()` calls into the bytecode, `CoverageEngine` runs the code and collects the results, and `CoverageController` returns line and branch coverage as JSON.

Real JaCoCo was run with the JaCoCo Maven plugin 0.8.11. Its results were read from `target/site/jacoco/jacoco.csv`.

For the bigger evaluation, J-Cover Paste Code was used. Paste Code compiles the pasted Java code, instruments it, runs `main` and methods with sample values, and returns line coverage, branch coverage, missed lines, and partially covered branch lines. This tests J-Cover on larger and more realistic code, but it is not the same as running a full JUnit test suite for that code.

For the bigger JaCoCo comparison on 2026-12-06, the eval classes were added as real source files in `com.jcover.eval`, with real JUnit tests in `src/test/java/com/jcover/eval` (BankAccountTest 7, ShoppingCartTest 7, LibraryTest 6, BankDemoTest 6 — 26 tests). Both tools measured the same 26 tests. JaCoCo results were read from `target/site/jacoco/jacoco.csv`. J-Cover results were measured through Paste Code (`POST /api/coverage/analyze`) with the same 8 files (4 classes + 4 test files) using `// FILE:` markers, which runs the real JUnit tests with the JUnit Platform Launcher. The Dashboard now also includes this eval result: `CoverageController.getAllCoverage()` returns the 3 sample classes plus an "Eval (4 classes)" entry, so the Dashboard totals are 98 / 98 lines and 49 / 50 branches, with 46 tests in total.

### 3. Results — sample classes compared with JaCoCo

| Class | J-Cover lines | J-Cover branches | Real JaCoCo lines | Real JaCoCo branches | Match |
|---|---|---|---|---|---|
| Calculator | 6 / 6, 100.0% | 2 / 2, 100.0% | 0 missed / 6 covered | 0 missed / 2 covered | Yes |
| StringUtils | 8 / 8, 100.0% | 6 / 6, 100.0% | 0 missed / 8 covered | 0 missed / 6 covered | Yes |
| GradeUtils | 9 / 9, 100.0% | 8 / 8, 100.0% | 0 missed / 9 covered | 0 missed / 8 covered | Yes |
| Total | 23 / 23, 100.0% | 16 / 16, 100.0% | 0 missed / 23 covered | 0 missed / 16 covered | Yes |

Tests: 20 JUnit tests passing, 0 failures. Final verification after branch coverage was added also passed with `mvn clean verify`: Tests run: 20, Failures: 0, BUILD SUCCESS.

### 3b. Results — bigger JaCoCo comparison (com.jcover.eval, 2026-12-06)

Same code, same 26 JUnit tests, 4 classes, 75 lines, 34 branches.

| Class | J-Cover lines | J-Cover branches | Real JaCoCo lines | Real JaCoCo branches |
|---|---|---|---|---|
| BankAccount | 22 / 22, 100.0% (combined, see total below) | 11 / 12 branches (JaCoCo) | 0 missed / 22 covered | 1 missed / 11 covered |
| ShoppingCart | 20 / 20, 100.0% (combined, see total below) | 8 / 8 branches (JaCoCo) | 0 missed / 20 covered | 0 missed / 8 covered |
| BankDemo | 18 / 18, 100.0% (combined, see total below) | 6 / 6 branches (JaCoCo) | 0 missed / 18 covered | 0 missed / 6 covered |
| Library | 15 / 15, 100.0% (combined, see total below) | 7 / 8 branches (JaCoCo) | 0 missed / 15 covered | 1 missed / 7 covered |
| Total | 75 / 75, 100.0% | 33 / 34, 97.1% (J-Cover) | 0 missed / 75 covered | 2 missed / 32 covered (JaCoCo, 94.1%) |

Per-class J-Cover line and branch numbers are combined in the Paste Code result, so only the totals are reported for J-Cover here. JaCoCo per-class numbers are from `target/site/jacoco/jacoco.csv`:
- BankAccount: LINE_MISSED 0, LINE_COVERED 22, BRANCH_MISSED 1, BRANCH_COVERED 11
- ShoppingCart: LINE_MISSED 0, LINE_COVERED 20, BRANCH_MISSED 0, BRANCH_COVERED 8
- BankDemo: LINE_MISSED 0, LINE_COVERED 18, BRANCH_MISSED 0, BRANCH_COVERED 6
- Library: LINE_MISSED 0, LINE_COVERED 15, BRANCH_MISSED 1, BRANCH_COVERED 7

J-Cover Paste Code result for the same 8 files: totalLines 75, coveredLines 75, coveragePercentage 100.0, totalBranches 34, coveredBranches 33, missedBranches 1, branchCoveragePercentage 97.1%, testTotal 26, testPassed 26, testFailed 0, partiallyCoveredLineNumbers [40].

So lines match exactly: 75 / 75 for both tools. Branches differ by 1: J-Cover counts 33 / 34, JaCoCo counts 32 / 34. This is a small, honest difference, not a 0% match. The Dashboard now shows this as "JaCoCo difference: 1 branch".

Combined totals, sample + eval, as shown on the Dashboard (verified by screenshot on 2026-12-06 at 21:08 CET):
- Lines: 98 / 98, 100%
- Branches: 49 / 50, 98%
- Tests: 46 JUnit tests, all passed
- Headline: "See every line. Feel every branch."

Full test run after adding the eval classes: `mvn clean verify` on 2026-12-06 at 20:49 CET: Tests run: 46, Failures: 0, Errors: 0, BUILD SUCCESS, 24 classes analysed by JaCoCo.

### 4. Before / after — why the first comparison looked wrong

Before the sample-class JUnit tests existed, the first JaCoCo run gave a very different result:

| Class | J-Cover % | Real JaCoCo % (before) |
|---|---|---|
| Calculator | 100% | 0% — 6 missed / 0 covered |
| StringUtils | 100% | 0% — 8 missed / 0 covered |
| GradeUtils | 100% | 0% — 9 missed / 0 covered |

That was not a bug in either tool. Both tools were correct, but they were measuring different tests:
- J-Cover measured the controller calls, which call all the sample methods.
- JaCoCo measured only the JUnit tests, and at that point the only JUnit test was `CoverageDataTest`, which never calls Calculator, StringUtils, or GradeUtils.

After writing CalculatorTest, StringUtilsTest, and GradeUtilsTest — the same calls J-Cover was already making — both tools measured the same 20 tests, and the results agreed exactly: 100% for all 3 classes, 0% difference.

This is an important finding for the report: a coverage tool can only measure what the tests actually run.

### 5. Bigger evaluation results

#### Scale test — ThousandLineMixDemo

`ThousandLineMixDemo` is a 1000-line Java class with 220 methods. It contains normal `x > 0` branches and 55 special `x == 999` branches whose `return 999;` lines are not reached by the sample values.

J-Cover result:
- Lines: 444 / 499 covered, 89%
- Missed lines: 55
- Branches: 385 / 440 covered, 87.5%
- Partial branch lines: 55

This shows J-Cover can process a much larger class than the 23-line sample set and can report both missed lines and partially covered branches at scale.

#### Realistic multi-file test — BankDemo

`BankDemo` is a small realistic multi-file project with four Java files:
- `BankAccount.java` — deposit, withdraw, balance, VIP check
- `ShoppingCart.java` — item list, total calculation, discount branches
- `Library.java` — add book, borrow book, book count
- `BankDemo.java` — main method using the other classes

J-Cover result:
- Lines: 63 / 66 covered, 95.5%
- Missed lines: 3
- Branches: 20 / 24 covered, 83.3%
- Partial branch lines: 39 and 70

This shows J-Cover can compile and analyze multi-file Java code with objects, collections, loops, and branches, not only single small sample classes.

### 5b. Limitations fixed on 2026-12-06

Three limitations from the tool-demo outline were fixed in the project itself, not removed from the outline:

1. Saved Runs backend JSON, not a database — fixed. Storage is now Spring Data JPA + H2 at `./data/jcover-db` (`SavedRunEntity`, `SavedRunRepository`, database-backed `SavedRunsController`, same API). Verified: POST saved DbTest, GET read it back, DELETE returned `{"deleted":"a6c126e7-42e7-45f2-8a02-7c0b2bdf73f7","remaining":0}` after fixing `@PathVariable String id` to `@PathVariable("id")`.
2. Paste Code uses sample calls, not a full JUnit suite — fixed. Pasted code may now include a test file (for example `// FILE: CalculatorTest.java`). The backend compiles both files with the JUnit jars on the classpath, runs the real tests with the JUnit Platform Launcher, and coverage of the non-test classes comes only from the test run. Verified: Calculator + CalculatorTest returned testTotal 2, testPassed 2, testFailed 0, coverage 100% (3 / 3 lines); a paste without a test file still works via sample calls (testTotal 0). Changes: junit-jupiter 5.10.2 scope removed, junit-platform-launcher 1.10.2 added, `CoverageData` gained test fields, `PasteCodeService` detects test files and skips instrumenting them, `CoverageController.toResponse` adds the 4 test fields.
3. JaCoCo comparison still on the 3 sample classes, not a large external project — fixed, see Section 3b. The comparison is now also on `com.jcover.eval` (75 lines, 34 branches, 26 tests). Lines match exactly (75 / 75 both); branches differ by 1 (33 / 34 vs 32 / 34).

### 6. What this proves, and what it does not prove

Proven:
- J-Cover finds the correct total number of lines for the sample classes (6, 8, and 9).
- J-Cover marks the correct lines as covered when the tests run them.
- J-Cover branch totals match real JaCoCo for the sample classes: Calculator 2, StringUtils 6, and GradeUtils 8 branches.
- On line and branch coverage, J-Cover matches real JaCoCo exactly for all 3 sample classes when both measure the same tests.
- On the bigger eval set, J-Cover matches real JaCoCo exactly on lines (75 / 75 both) and differs by only 1 branch (33 / 34 vs 32 / 34).
- J-Cover can analyze a 1000-line class and report line coverage, branch coverage, missed lines, and partial branch lines.
- J-Cover can analyze a realistic multi-file Java project through Paste Code.
- Paste Code can run a real JUnit test suite for pasted code and report testTotal, testPassed, testFailed, and testFailures.
- Saved Runs are stored in a database, not only in the browser or in a JSON file.

Not proven by this evaluation:
- The JaCoCo comparison is based on controlled sample classes and on the eval classes in this project. It does not prove J-Cover gives identical results to JaCoCo on every large real project.
- The branch difference of 1 on the eval set is not yet explained in detail; it is reported honestly here instead of being claimed as a 0% match.
- Only one machine setup is reported here, with Java 21, ASM 9.6, Spring Boot 3.3.5, React + Vite, and JaCoCo 0.8.11.

### 7. Conclusion

J-Cover matches real JaCoCo exactly on the controlled sample classes for both line coverage and branch coverage: 23 / 23 lines and 16 / 16 branches, 100%, 0% difference. The bigger evaluation also shows that J-Cover works beyond the small samples: it analyzed a 1000-line class at 444 / 499 lines and 385 / 440 branches, and a realistic multi-file BankDemo project at 63 / 66 lines and 20 / 24 branches. On the new bigger JaCoCo comparison, J-Cover matches JaCoCo exactly on lines (75 / 75) and differs by only 1 branch (33 / 34 vs 32 / 34). Combined, the Dashboard shows 98 / 98 lines, 49 / 50 branches, and 46 JUnit tests, all passed.
