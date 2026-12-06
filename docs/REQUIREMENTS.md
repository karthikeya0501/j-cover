# J-Cover — Phase 1 Requirements Specification

## 1. Project title

J-Cover: A Java Code Coverage Analysis Tool for Measuring Test Effectiveness

J-Cover is a personal Master's project. It is a JaCoCo-like Java code coverage tool, built from scratch as an application, not by using the JaCoCo library as its engine.

## 2. Problem

Developers need to know how much of their code their tests actually run. Without that, untested code can stay hidden, and a passing test suite can give a false sense of safety.

Existing tools such as JaCoCo measure this well, but they are complex, ready-made tools. The goal of this project is to build a working coverage tool from scratch, understand how it works inside, and then prove that it measures correctly by comparing it with real JaCoCo.

## 3. Objectives

1. Build a working Java code coverage engine from scratch, using ASM bytecode instrumentation.
2. Measure line coverage: total lines, covered lines, missed lines, and coverage percentage, for each class.
3. Provide a REST API so the coverage results can be read by other tools.
4. Provide an interactive web dashboard so the coverage results can be seen, with the source code and the missed lines highlighted.
5. Compare J-Cover with real JaCoCo on the same code and the same tests, and show whether they agree.

## 4. Functional requirements

### FR1 — Analyse a class
The system shall analyse a Java class and find its total number of code lines and its method names.
- Implemented by: `ClassAnalyzer` (ASM tree API)

### FR2 — Instrument a class
The system shall instrument a class at bytecode level, so that when a line runs, it is recorded as covered.
- Implemented by: `Instrumenter` (ASM Visitor), `CoverageRecorder`

### FR3 — Calculate coverage
The system shall calculate, for each class: total lines, covered lines, missed lines, coverage percentage, and the lists of covered and missed line numbers.
- Implemented by: `CoverageData`, `CoverageEngine`

### FR4 — Generate a report
The system shall generate an HTML coverage report.
- Implemented by: `ReportGenerator`, output `target/coverage-report.html`

### FR5 — Provide a REST API
The system shall provide a REST API that returns coverage as JSON, for one class and for all classes.
- Implemented by: `CoverageController`, Spring Boot
- Endpoints: `GET /api/coverage`, `GET /api/coverage/calculator`, `GET /api/coverage/stringutils`, `GET /api/coverage/gradeutils`

### FR6 — Provide a dashboard
The system shall provide a web dashboard that shows line coverage, tests executed, uncovered lines, lines covered, a coverage trend, and a code viewer that colours lines green (covered), red (missed), and grey (not a code line).
- Implemented by: React + Vite dashboard, `App.jsx`, at `http://localhost:5173/`

### FR7 — Compare with JaCoCo
The system shall be compared with real JaCoCo (0.8.11) on the same classes and the same JUnit tests, and the comparison shall be recorded.
- Result, verified: J-Cover 100% = real JaCoCo 100% for Calculator (6/6), StringUtils (8/8), and GradeUtils (9/9), total 23/23, with 20 JUnit tests passing.

## 5. Non-functional requirements

- **NFR1 — Language and platform:** Java 21, Maven, IntelliJ IDEA.
- **NFR2 — Instrumentation:** ASM 9.6.
- **NFR3 — Backend:** Spring Boot 3.3.5, Java 21.
- **NFR4 — Frontend:** React + Vite, Node.js 26, npm 11.
- **NFR5 — Testing:** JUnit 5.10.2, 20 tests passing, 0 failures.
- **NFR6 — Usability:** One step at a time, with a check after each step; the dashboard must show real data from the API, not hard-coded numbers, except for the trend history which is recorded from real runs.
- **NFR7 — Reproducibility:** Coverage must be reproducible from the same tests — running the same tests again must give the same coverage.

## 6. Scope

In scope:
- Line coverage for Java classes, measured by the J-Cover engine.
- REST API and React dashboard.
- HTML report.
- Comparison with real JaCoCo on sample classes.

Out of scope for this project:
- Branch coverage measurement in the J-Cover engine (JaCoCo reports it, J-Cover does not claim it).
- PostgreSQL storage — this was in the original architecture plan, but it has not been implemented; coverage is currently held in memory and returned by the API.
- Git / GitLab — the project will be pushed to GitLab only after it is finished.

## 7. Sample classes used for testing

- `com.jcover.sample.Calculator` — add, subtract, checkPositive — 6 lines
- `com.jcover.sample.StringUtils` — reverse, isEmpty, capitalize — 8 lines
- `com.jcover.sample.GradeUtils` — getGrade, isPassing — 9 lines

Total: 23 lines, all covered, 100%.
