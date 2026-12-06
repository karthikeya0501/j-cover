# J-Cover — Technical Report
## Phase 8 — Documentation

## 1. Introduction

J-Cover: A Java Code Coverage Analysis Tool for Measuring Test Effectiveness.

J-Cover is a personal Master's project. It is a JaCoCo-like Java code coverage tool, built from scratch as an application, using ASM bytecode instrumentation. It is not built by using the JaCoCo library as its engine.

The full requirements are in `docs/REQUIREMENTS.md`, the design is in `docs/UML.md`, and the evaluation results are in `docs/EVALUATION.md`. This report summarises all three, plus how the system was built and what was found.

### High-level overview

At a high level, J-Cover takes Java code, uses ASM to add tracking into the bytecode, runs the code, records which lines and branches executed, calculates line and branch coverage percentages, and shows the result in the dashboard. Covered lines are green, missed lines are red, partially covered branch lines are orange, and non-code lines are grey.

J-Cover also supports code pasting. A user can paste one Java file, or multiple files with `// FILE: Name.java` markers, into the Paste Code page; the backend compiles it, instruments it, runs it with sample calls, and returns line and branch coverage with green, red, orange, and grey lines. The result can be saved automatically or manually, loaded again from backend Saved Runs, and viewed on the Dashboard.

Calculator, StringUtils, and GradeUtils are sample classes used as controlled test subjects. They are not the main tool. They were evaluated because J-Cover needs Java code to measure, and their small size makes the expected result easy to verify against real JaCoCo.

## 2. Problem and objectives

Developers need to know how much of their code their tests actually run. Without that, untested code can stay hidden, and a passing test suite can give a false sense of safety.

Objectives:
1. Build a working Java code coverage engine from scratch, using ASM bytecode instrumentation.
2. Measure line and branch coverage: total lines, covered lines, missed lines, total branches, covered branches, missed branches, and coverage percentages, for each class.
3. Provide a REST API so the coverage results can be read by other tools.
4. Provide an interactive web dashboard so the coverage results can be seen, with the source code and the missed lines highlighted.
5. Compare J-Cover with real JaCoCo on the same code and the same tests, and show whether they agree.
6. Let users paste Java code into the dashboard and automatically calculate coverage with green, red, orange, and grey lines.

## 3. Architecture

React Dashboard → Spring Boot API → Coverage Engine → ASM → CoverageData → Report / JaCoCo comparison

- **Frontend:** React + Vite dashboard at `http://localhost:5173/`, file `j-cover-web/src/App.jsx`
- **Backend:** Spring Boot 3.3.5, `JCoverApplication`, `CoverageController`, `SavedRunsController`, API at `http://localhost:8080/api/coverage`
- **Core engine:** Java 21, ASM 9.6, Maven project `j-cover`, groupId `com.jcover`
- **Testing:** JUnit 5.10.2
- **Paste-code service:** `PasteCodeService` compiles pasted Java source, including multi-file pastes with `// FILE: Name.java` markers, instruments the compiled classes, runs sample calls, and returns line and branch coverage.
- **Saved Runs storage:** backend JSON file `data/saved-runs.json`, managed through `SavedRunsController`.

See `docs/UML.md` for the full Class Diagram, Sequence Diagram, and Architecture Diagram.

## 4. Implementation

### 4.1 Core engine

- `ClassAnalyzer` — ASM tree API, finds total lines, method names, and branch outcomes for a class.
- `Instrumenter` — ASM tree instrumentation, inserts `CoverageRecorder.record(className, line)` calls at lines and `CoverageRecorder.recordBranch(className, branchKey)` calls for branch outcomes.
- `CoverageRecorder` — stores covered lines and covered branches per class.
- `CoverageData` — stores one class: total lines, covered lines, missed lines, line coverage percentage, covered / missed line numbers, total branches, covered branches, missed branches, branch coverage percentage, and partially covered branch lines.
- `CoverageEngine` — ties Analyzer, Instrumenter, and Recorder together: `analyze()`, `loadInstrumented()`, `finish()`.
- `ReportGenerator` — generates `target/coverage-report.html`.

### 4.2 Backend

`CoverageController` runs the engine for each sample class and returns JSON with line and branch fields:
- `GET /api/coverage` — all classes
- `GET /api/coverage/calculator`
- `GET /api/coverage/stringutils`
- `GET /api/coverage/gradeutils`
- `POST /api/coverage/analyze` — analyzes pasted Java code sent from the dashboard

`SavedRunsController` stores saved Paste Code runs in the backend:
- `GET /api/saved-runs`
- `POST /api/saved-runs`
- `DELETE /api/saved-runs/{id}`

`PasteCodeService` supports bigger single-file Java code and multi-file pastes using `// FILE: Name.java` markers. It compiles the pasted source, instruments the compiled classes, runs the main method when present, calls methods with sample values, maps covered lines and branches back to the displayed paste, and combines the result into one coverage response.

### 4.3 Frontend

The React dashboard fetches `http://localhost:8080/api/coverage` and shows:
- Line Coverage, Branches Covered, Tests Executed, and Uncovered Lines
- Coverage Trend and Coverage Overview
- Source Code Coverage, with a code viewer that colours lines green (covered), red (missed), orange (partial branch), and grey (not a code line)
- Errors / Missed Lines box, including branch warnings
- Pages for Projects, Test Runs, Coverage Reports, and Comparison (J-Cover vs real JaCoCo)
- Paste Code page for analyzing pasted Java code, including multi-file pastes
- Autosave for the current draft, a manual Save button, and backend Saved Runs
- Pasted Code Coverage section on the Dashboard, with View Code buttons that open the saved pasted code

## 5. Sample classes

The sample classes were chosen to exercise different kinds of logic in a controlled way. Calculator checks simple methods and an if/else, StringUtils checks string handling with null and empty cases, and GradeUtils checks several grade branches.

- `com.jcover.sample.Calculator` — add, subtract, checkPositive — 6 lines
- `com.jcover.sample.StringUtils` — reverse, isEmpty, capitalize — 8 lines
- `com.jcover.sample.GradeUtils` — getGrade, isPassing — 9 lines

Total: 23 lines.

Tests: 20 JUnit tests passing, 0 failures — CalculatorTest 4, StringUtilsTest 7, GradeUtilsTest 6, CoverageDataTest 3.

## 6. Evaluation — summary

See `docs/EVALUATION.md` for the full evaluation.

| Class | J-Cover lines | J-Cover branches | Real JaCoCo | Match |
|---|---|---|---|---|
| Calculator | 100% — 6/6 | 100% — 2/2 | 100% lines and branches | Yes |
| StringUtils | 100% — 8/8 | 100% — 6/6 | 100% lines and branches | Yes |
| GradeUtils | 100% — 9/9 | 100% — 8/8 | 100% lines and branches | Yes |
| Total | 100% — 23/23 | 100% — 16/16 | 100% lines and branches | Yes |

Real JaCoCo 0.8.11 was run from the command line:
```bash
mvn org.jacoco:jacoco-maven-plugin:0.8.11:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.11:report
```

Before the sample-class JUnit tests existed, JaCoCo reported 0% for all 3 classes, while J-Cover reported 100%. That was not a bug in either tool — they were measuring different tests. After the same 20 tests were used for both, they agreed exactly, 0% difference.

JaCoCo is also configured in `pom.xml`, so `mvn clean verify` runs the tests and generates the JaCoCo report automatically. This was re-confirmed after branch coverage was added with Tests run: 20, Failures: 0, BUILD SUCCESS.

The bigger evaluation tested J-Cover beyond the small sample classes. `ThousandLineMixDemo`, a 1000-line class with 220 methods, showed 444 / 499 lines covered (89%) and 385 / 440 branches covered (87.5%). A realistic multi-file `BankDemo` project with `BankAccount`, `ShoppingCart`, `Library`, and `BankDemo` showed 63 / 66 lines covered (95.5%) and 20 / 24 branches covered (83.3%).

## 7. Limitations

- The JaCoCo comparison is based on controlled sample classes. The bigger evaluation shows J-Cover works on larger and realistic code, but it does not prove identical results to JaCoCo on every large real project.
- J-Cover measures line and branch coverage. It does not provide every JaCoCo report type, such as a full method-coverage report.
- PostgreSQL storage was in the original architecture plan, but it has not been implemented. Saved Runs are stored in a backend JSON file instead.
- Paste Code automatic sample calls are useful for demos and evaluation, but they are not the same as a full professional JUnit test suite.
- Pasted code that needs keyboard input, external libraries, or has an infinite loop is not suitable for automatic analysis.
- Only one machine setup, with Java 21, ASM 9.6, Spring Boot 3.3.5, React + Vite, and JaCoCo 0.8.11, is reported here.

## 8. Conclusion

J-Cover works as a complete application: a working coverage engine, a REST API, and an interactive dashboard. On line and branch coverage, it matches real JaCoCo exactly for all 3 sample classes when both measure the same tests: 23 / 23 lines and 16 / 16 branches covered, 100%, 0% difference.

The paste-code extension makes the tool more interactive: users can paste Java code, run coverage automatically, see green, red, orange, and grey lines, save runs in the backend, and view pasted-code results on the Dashboard. The bigger evaluation also shows J-Cover can analyze a 1000-line class and a realistic multi-file project.

## 9. Future work

- Compare J-Cover with JaCoCo on more real Java projects with full JUnit test suites.
- Add method coverage and richer historical comparison between saved runs.
- Move Saved Runs storage from a JSON file to a database such as PostgreSQL.
- Support pasted code with external libraries in a safer isolated runner.
- Push the finished project to GitLab or GitHub and create a release zip from the pushed code.
