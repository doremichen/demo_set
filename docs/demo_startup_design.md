| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-PER-002 |
| **Title** | Startup Performance Demo Design Document |
| **Category** | Performance & Diagnostics |
| **Status** | Approved |

# Startup Performance Demo Design Document

This document outlines the architecture, design, and implementation details for the **Startup Performance Demo** module (`com.adam.app.demoset.performance`) in DemoApp. The package contains three demos: LeakCanary, Startup, and Benchmark.

---

## 1. Overview

### 1.1 Purpose
Demonstrates why slow initialization should not run on the main thread. It compares two ways to run the same tasks: one after another on the main thread, and in parallel in the background.

### 1.2 Scope
- Simulate five initialization tasks with fixed durations.
- Run them with a synchronous or an asynchronous strategy.
- Show the total time and the number of tasks.
- Out of scope: the real start of the app, the Jetpack App Startup library, and measuring dropped frames.

### 1.3 Learning Objectives
- See how work on the main thread blocks the screen.
- Run tasks in parallel with `async` and `awaitAll()`.
- Use the Strategy pattern to change the behavior.

### 1.4 References
- [App Startup Time](https://developer.android.com/topic/performance/vitals/launch-time)
- [Kotlin Coroutines on Android](https://developer.android.com/kotlin/coroutines)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Run all tasks one after another on the main thread with a button.
- **FR-02**: Run all tasks in parallel in the background with a second button.
- **FR-03**: Show the total time, the number of tasks, and a text for a blocked or a smooth screen.
- **FR-04**: Disable both buttons while the tasks are running.

### 2.2 Non-Functional Requirements
- **NFR-01**: Both strategies use the same tasks and return the same type of result.
- **NFR-02**: The asynchronous strategy must not block the main thread.

### 2.3 Use Cases
- **UC-01**: Execute Startup (`ExecuteStartupUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `StartupDemoActivity`, `StartupScreen` (Jetpack Compose), and `StartupViewModel`.
- **Domain**: `ExecuteStartupUseCase`, the interface `StartupRepository`, and the models.
- **Framework**: `StartupRepositoryImpl` has the list of tasks. `StartupStrategy` has two implementations.
- The Activity creates all objects. The demo does not use Hilt.
- The use case depends on `StartupStrategy`, which is in the framework package.

### 3.2 Architecture
```mermaid
graph TD
    UI["StartupDemoActivity / StartupScreen"] --> VM["StartupViewModel"]
    VM --> UC["ExecuteStartupUseCase"]
    UC --> Repo["StartupRepository"]
    UC --> Strat["StartupStrategy"]
    Strat --> Sync["SyncBlockingStrategy"]
    Strat --> Async["AsyncStartupStrategy"]
    Sync --> Main["Main thread"]
    Async --> IO["Dispatchers.IO"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class StartupDemoActivity
    class StartupViewModel {
        -MutableStateFlow _uiState
        +StateFlow uiState
        +runSyncStartup()
        +runAsyncStartup()
        -runStartup(StartupStrategy strategy)
    }
    class StartupUiState {
        +boolean isLoading
        +ExecutionResult result
        +String errorMessage
    }
    class ExecuteStartupUseCase {
        +invoke(StartupStrategy strategy) ExecutionResult
    }
    class StartupRepository {
        <<interface>>
        +getPredefinedTasks() List
    }
    class StartupRepositoryImpl
    class StartupStrategy {
        <<interface>>
        +initialize(List tasks) ExecutionResult
    }
    class SyncBlockingStrategy
    class AsyncStartupStrategy
    class InitializationTask {
        +String id
        +String name
        +long durationMs
        +boolean isCriticalForLaunch
    }
    class ExecutionResult {
        +long timeElapsedMs
        +boolean isJankOccurred
        +int initializedTaskCount
    }
    StartupDemoActivity --> StartupViewModel : creates
    StartupViewModel --> StartupUiState
    StartupViewModel --> ExecuteStartupUseCase : uses
    ExecuteStartupUseCase --> StartupRepository
    ExecuteStartupUseCase ..> StartupStrategy : runs
    StartupRepositoryImpl ..|> StartupRepository
    SyncBlockingStrategy ..|> StartupStrategy
    AsyncStartupStrategy ..|> StartupStrategy
    StartupRepository ..> InitializationTask
    StartupStrategy ..> ExecutionResult
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as StartupViewModel
    participant UC as ExecuteStartupUseCase
    participant St as AsyncStartupStrategy
    participant IO as Dispatchers.IO
    User->>VM: runAsyncStartup()
    VM->>VM: isLoading = true
    VM->>UC: invoke(strategy)
    UC->>St: initialize(tasks)
    St->>IO: start all tasks in parallel
    Note over VM,IO: the main thread is free
    IO-->>St: all tasks finished
    St-->>VM: ExecutionResult
    VM->>VM: show the result
```

### 3.5 State Management
- `StartupUiState` has the loading state, the result, or an error message.
- With the synchronous strategy, the main thread is blocked directly after `isLoading` is set. The progress indicator is therefore not visible, and the screen does not react.

### 3.6 Data Design

| Task | Duration | Critical |
| :--- | :--- | :--- |
| Database Init | 300 ms | yes |
| Network Config | 200 ms | yes |
| Analytics SDK | 500 ms | no |
| Image Cache | 400 ms | no |
| Local Storage | 150 ms | yes |

- The tasks only wait with `Thread.sleep()`. The value "critical" is not used by the strategies.
- `isJankOccurred` is not measured. It is always true for the synchronous and false for the asynchronous strategy.

---

## 4. Implementation Details

### 4.1 Key Components
- **`StartupDemoActivity`**: Creates the objects and shows the Compose screen.
- **`StartupScreen`**: Shows the buttons and the result in red or green.
- **`StartupViewModel`**: Selects the strategy and keeps the state.
- **`SyncBlockingStrategy`**: Runs the tasks one after another in the current thread.
- **`AsyncStartupStrategy`**: Runs the tasks in parallel on `Dispatchers.IO`.

### 4.2 Android APIs Used
- Kotlin coroutines: `viewModelScope`, `withContext()`, `async`, and `awaitAll()`
- `SystemClock.elapsedRealtime()`
- Jetpack Compose with Material 3, and `StateFlow`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.

### 4.4 Lifecycle Handling
- The ViewModel keeps the result during a configuration change.
- Coroutines run in `viewModelScope`. A running `Thread.sleep()` is not interrupted when the screen is closed.

### 4.5 Error Handling
- Exceptions are caught, and the message is shown in the error color.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Tap Sync Blocking Startup.
2. Tap Async Optimized Startup.

### 5.2 Expected Results
1. The screen does not react for about 1.6 seconds. The red result shows a time of about 1550 ms and 5 tasks.
2. The progress indicator is shown. The green result shows a time of about 500 ms and 5 tasks.

### 5.3 Known Limitations
- The demo simulates the start of an app. It does not measure or change the real start of DemoApp.
- The result for a blocked screen is a fixed value for each strategy.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [App Startup Library](https://developer.android.com/topic/libraries/app-startup), which this demo does not use
- Related demo: [demo_benchmark_design.md](demo_benchmark_design.md)
