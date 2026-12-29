| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-PER-003 |
| **Title** | Benchmark Performance Demo Design Document |
| **Category** | Performance & Diagnostics |
| **Status** | Approved |

# Benchmark Performance Demo Design Document

This document outlines the architecture, design, and implementation details for the **Benchmark Performance Demo** module (`com.adam.app.demoset.performance`) in DemoApp. The package contains three demos: LeakCanary, Startup, and Benchmark.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how a benchmark screen can be built: measure the time of a code block, start and stop a UI session, and show both as a report. The measured values are simulated now.

### 1.2 Scope
- Measure the time of a code block, which only waits 100 ms.
- Start and stop a UI session, which returns a report with fixed values.
- Show the reports on the screen.
- Out of scope: the Jetpack Benchmark libraries, and real algorithms.

### 1.3 Learning Objectives
- Measure a time with `System.nanoTime()`.
- Know the values of a UI benchmark: median frame time, jank count, and jank rate.
- See how `FrameMetrics` can be collected (`AndroidFrameMetricsCollector`, not connected yet).
- Separate the measurement from the screen with a repository and use cases.

### 1.4 References
- [Benchmark Your App](https://developer.android.com/topic/performance/benchmarking/benchmarking-overview)
- [FrameMetrics](https://developer.android.com/reference/android/view/FrameMetrics)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Run the algorithm benchmark with a button, and show the time.
- **FR-02**: Start and stop a UI session with two buttons, and show a report after the stop.
- **FR-03**: Show scenario, type, time, median frame time, jank count, and jank rate for each report.
- **FR-04**: Disable the start buttons while a benchmark is running.

### 2.2 Non-Functional Requirements
- **NFR-01**: Use the same report type for both benchmarks.
- **NFR-02**: Keep the measurement behind an interface, so that it can be replaced.

### 2.3 Use Cases
- **UC-01**: Run Algorithm Benchmark (`RunAlgorithmBenchmarkUseCase`)
- **UC-02**: Manage UI Benchmark (`ManageUiBenchmarkUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `BenchmarkDemoActivity`, `BenchmarkScreen` (Jetpack Compose), and `BenchmarkViewModel`.
- **Domain**: Two use cases, the interface `BenchmarkRepository`, and the models.
- **Framework**: `BenchmarkRepositoryImpl` measures the code block, and returns simulated UI values.
- `AndroidFrameMetricsCollector` can collect real frame times, but no other class uses it.
- The Activity creates all objects. The demo does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["BenchmarkDemoActivity / BenchmarkScreen"] --> VM["BenchmarkViewModel"]
    VM --> UC1["RunAlgorithmBenchmarkUseCase"]
    VM --> UC2["ManageUiBenchmarkUseCase"]
    UC1 --> Repo["BenchmarkRepository"]
    UC2 --> Repo
    Impl["BenchmarkRepositoryImpl"] -.->|implements| Repo
    Collector["AndroidFrameMetricsCollector (not used)"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class BenchmarkDemoActivity
    class BenchmarkViewModel {
        -MutableStateFlow _uiState
        +StateFlow uiState
        +runAlgorithmComparison()
        +startUiBenchmark()
        +stopUiBenchmark()
    }
    class BenchmarkUiState {
        +boolean isRunning
        +BenchmarkReport algorithmReport
        +BenchmarkReport uiReport
    }
    class RunAlgorithmBenchmarkUseCase {
        +invoke(String scenarioName, Function algorithmBlock) BenchmarkReport
    }
    class ManageUiBenchmarkUseCase {
        +startSession()
        +stopSession(String scenarioName) BenchmarkReport
    }
    class BenchmarkRepository {
        <<interface>>
        +startUiTracking()
        +stopUiTracking(String scenarioName) BenchmarkReport
        +runAlgorithmBenchmark(String scenarioName, Function block) BenchmarkReport
    }
    class BenchmarkRepositoryImpl
    class AndroidFrameMetricsCollector {
        +startCollection(Activity activity)
        +stopCollection(Activity activity, String scenarioName) BenchmarkReport
    }
    class BenchmarkReport {
        +BenchmarkType type
        +String testScenarioName
        +double medianFrameTimeMs
        +long executionTimeNs
        +int jankCount
        +int totalFramesTracked
        +double jankPercentage
    }
    BenchmarkDemoActivity --> BenchmarkViewModel : creates
    BenchmarkViewModel --> BenchmarkUiState
    BenchmarkViewModel --> RunAlgorithmBenchmarkUseCase
    BenchmarkViewModel --> ManageUiBenchmarkUseCase
    RunAlgorithmBenchmarkUseCase --> BenchmarkRepository
    ManageUiBenchmarkUseCase --> BenchmarkRepository
    BenchmarkRepositoryImpl ..|> BenchmarkRepository
    BenchmarkRepository ..> BenchmarkReport
    AndroidFrameMetricsCollector ..> BenchmarkReport
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as BenchmarkViewModel
    participant Repo as BenchmarkRepositoryImpl
    User->>VM: runAlgorithmComparison()
    VM->>Repo: runAlgorithmBenchmark(name, block)
    Repo->>Repo: measure the block (100 ms wait)
    Repo-->>VM: report with the time
    User->>VM: startUiBenchmark()
    VM->>Repo: startUiTracking() (empty)
    User->>VM: stopUiBenchmark()
    VM->>Repo: stopUiTracking(name)
    Repo-->>VM: report with fixed values
```

### 3.5 State Management
- `BenchmarkUiState` keeps the running state and the last report of each type.
- The algorithm benchmark blocks the main thread, so its progress indicator is not visible.

### 3.6 Data Design

| Report | Type | Values |
| :--- | :--- | :--- |
| Algorithm Comparison | `MICRO_ALGORITHM` | measured time, all frame values are 0 |
| UI Scrolling | `MACRO_UI` | fixed: median 8.3 ms, 2 of 120 frames with jank, time 0 |

- `jankPercentage` is calculated from the jank count and the number of frames (1.67 % for the fixed values).
- Reports are kept only in memory.

---

## 4. Implementation Details

### 4.1 Key Components
- **`BenchmarkDemoActivity`**: Creates the objects and shows the Compose screen.
- **`BenchmarkScreen`**: Shows the buttons and the report cards.
- **`BenchmarkViewModel`**: Runs the benchmarks and keeps the reports.
- **`BenchmarkRepositoryImpl`**: Measures the block, and returns the simulated UI report.
- **`AndroidFrameMetricsCollector`**: Collects the frame times of a window in its own thread. It counts each frame above 16 ms as jank.

### 4.2 Android APIs Used
- `System.nanoTime()`
- `Window.OnFrameMetricsAvailableListener` and `FrameMetrics` (only in the class that is not used)
- Jetpack Compose with Material 3, and `StateFlow`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.
- The project has no Jetpack Benchmark dependency and no benchmark module.

### 4.4 Lifecycle Handling
- The ViewModel keeps the reports and the running state during a configuration change.
- A UI session that is not stopped has no effect, because nothing is collected.

### 4.5 Error Handling
- There is no error handling. The simulated code does not throw exceptions.
- The jank rate is 0 if no frames were counted.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Tap Run Algorithm Benchmark.
2. Tap Start UI Tracking.
3. Tap Stop and Generate Report.

### 5.2 Expected Results
1. A report with a time of about 100 ms is shown.
2. The progress indicator is shown, and only the stop button is active.
3. A report with a median of 8.30 ms, 2 janks, and a rate of 1.67 % is shown.

### 5.3 Known Limitations
- The algorithm benchmark does not compare algorithms. It only measures a wait of 100 ms.
- The UI report always shows the same values. The screen does not tell the user that they are simulated.
- One measurement without a warm-up is not a reliable benchmark. Use Jetpack Benchmark for real values.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview), which this demo does not use
- Related demos: [demo_leakcanary_design.md](demo_leakcanary_design.md), [demo_startup_design.md](demo_startup_design.md)
