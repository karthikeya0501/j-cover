# J-Cover — UML Diagrams
## Phase 2 — Architecture and Design

### 1. Class Diagram — Core Engine + Backend + Sample Classes

```mermaid
classDiagram
    class CoverageData {
        -String className
        -Set~Integer~ allLines
        -Set~Integer~ coveredLines
        +addLine(int)
        +markCovered(int)
        +getTotalLines() int
        +getCoveredLines() int
        +getMissedLines() int
        +getCoveragePercentage() double
        +getCoveredLineNumbers() List~Integer~
        +getMissedLineNumbers() List~Integer~
    }
    class ClassAnalyzer {
        +analyze(Class) CoverageData
        +getMethodNames(Class) List~String~
    }
    class Instrumenter {
        +instrument(byte[]) byte[]
    }
    class CoverageRecorder {
        -Map~String, Set~Integer~~ coveredByClass
        +record(String, int) void
        +getCoveredLines(String) Set~Integer~
        +reset() void
    }
    class CoverageEngine {
        +analyze(Class) CoverageData
        +loadInstrumented(Class) Class
        +finish(Class) CoverageData
    }
    class ReportGenerator {
        +generateHtml(CoverageData, String) void
    }
    class CoverageController {
        +getCoverage() List~Map~
        +getCalculatorCoverage() Map
        +getStringUtilsCoverage() Map
        +getGradeUtilsCoverage() Map
    }
    class JCoverApplication {
        +main(String[]) void
    }
    class Calculator {
        +add(int, int) int
        +subtract(int, int) int
        +checkPositive(int) String
    }
    class StringUtils {
        +reverse(String) String
        +isEmpty(String) boolean
        +capitalize(String) String
    }
    class GradeUtils {
        +getGrade(int) String
        +isPassing(int) boolean
    }

    CoverageEngine --> ClassAnalyzer : uses
    CoverageEngine --> Instrumenter : uses
    CoverageEngine --> CoverageRecorder : uses
    CoverageEngine --> CoverageData : creates
    CoverageController --> CoverageEngine : uses
    CoverageController --> Calculator : calls
    CoverageController --> StringUtils : calls
    CoverageController --> GradeUtils : calls
    Instrumenter --> CoverageRecorder : calls record()
    ReportGenerator --> CoverageData : reads
    JCoverApplication --> CoverageController : starts

### 2. Sequence Diagram — How a coverage run works

```mermaid
sequenceDiagram
    participant User as User / Dashboard
    participant Controller as CoverageController
    participant Engine as CoverageEngine
    participant Analyzer as ClassAnalyzer
    participant Instrumenter as Instrumenter
    participant Recorder as CoverageRecorder
    participant Sample as Calculator / StringUtils / GradeUtils

    User->>Controller: GET /api/coverage
    Controller->>Engine: analyze(Calculator.class)
    Engine->>Analyzer: analyze(Calculator.class)
    Analyzer-->>Engine: CoverageData (total lines: 6)
    Engine->>Instrumenter: instrument(bytes)
    Instrumenter-->>Engine: instrumented bytes
    Engine->>Sample: load instrumented class
    Controller->>Sample: add(2, 3)
    Sample->>Recorder: record("Calculator", 10)
    Controller->>Sample: subtract(5, 3)
    Sample->>Recorder: record("Calculator", 14)
    Controller->>Sample: checkPositive(5)
    Sample->>Recorder: record("Calculator", 18)
    Sample->>Recorder: record("Calculator", 19)
    Controller->>Sample: checkPositive(-5)
    Sample->>Recorder: record("Calculator", 21)
    Engine->>Recorder: getCoveredLines("Calculator")
    Recorder-->>Engine: [7, 10, 14, 18, 19, 21]
    Engine->>Engine: finish() — covered 6, missed 0, 100%
    Engine-->>Controller: CoverageData (100%)
    Controller-->>User: JSON — totalLines 6, coveredLines 6, missedLines 0, coveragePercentage 100.0

### 3. Architecture Diagram — System overview

```mermaid
flowchart LR
    User[User / Browser] -->|opens localhost:5173| Dashboard[React Dashboard<br/>j-cover-web<br/>Vite + App.jsx]
    Dashboard -->|GET /api/coverage<br/>fetch| API[Spring Boot API<br/>localhost:8080<br/>CoverageController]
    API -->|uses| Engine[Coverage Engine<br/>CoverageEngine]
    Engine -->|analyze| Analyzer[ClassAnalyzer<br/>ASM tree API]
    Engine -->|instrument| Instrumenter[Instrumenter<br/>ASM Visitor]
    Instrumenter -->|record line| Recorder[CoverageRecorder<br/>coveredByClass map]
    Engine -->|finish| Data[CoverageData<br/>total / covered / missed]
    Data -->|JSON| API
    Data -->|HTML| Report[ReportGenerator<br/>target/coverage-report.html]
    API -->|JaCoCo comparison<br/>Phase 6| JaCoCo[Real JaCoCo 0.8.11<br/>target/site/jacoco/]
    Engine -->|JUnit tests| Tests[JUnit 5 tests<br/>20 tests, all passing]
