| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-PER-001 |
| **Title** | LeakCanary Performance Demo Design Document |
| **Category** | Performance & Diagnostics |
| **Status** | Approved |

# LeakCanary Performance Demo Design Document

This document outlines the architecture, design, and implementation details for the **LeakCanary Performance Demo** module (`com.adam.app.demoset.performance`) in DemoApp. The package contains three demos: LeakCanary, Startup, and Benchmark.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how a memory leak happens, and how to watch an object with LeakCanary.

### 1.2 Scope
- Create a leak on purpose, with a static list that keeps an object.
- Watch an object that is freed normally.
- Check the result with an own, simple check, and show it on the screen.
- Pass the same object to LeakCanary, which shows its own notifications.
- Out of scope: reading the heap dump or the leak trace of LeakCanary in this screen.

### 1.3 Learning Objectives
- Understand why a static reference causes a leak.
- Watch an object with `AppWatcher.objectWatcher`.
- Check with a `WeakReference` if an object was freed.
- Use LeakCanary only in debug builds, with different source sets.

### 1.4 References
- [LeakCanary](https://square.github.io/leakcanary/)
- [How LeakCanary Works](https://square.github.io/leakcanary/fundamentals-how-leakcanary-works/)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Create a leak with a button, and show a report after about 6 seconds.
- **FR-02**: Watch an object without a leak with a second button. First, all objects that were leaked before are released.
- **FR-03**: Show a dialog while the check is running.
- **FR-04**: Show the current status and a list of all reports with class, path, and estimated size.
- **FR-05**: Clear the list of reports.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not include LeakCanary in release builds.
- **NFR-02**: Keep the presentation and domain layers free of LeakCanary classes.
- **NFR-03**: The check itself must not keep a strong reference to the object.

### 2.3 Use Cases
- **UC-01**: Simulate Memory Leak (`SimulateMemoryLeakUseCase`)
- **UC-02**: Watch Instance (`WatchInstanceUseCase`)
- **UC-03**: Monitor Leak Reports (`MonitorLeakUseCase`)
- **UC-04**: Monitor Status (`MonitorStatusUseCase`)
- **UC-05**: Clear Leaked References (`ClearLeakedReferencesUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `LeakDemoActivity`, `LeakScreen` (Jetpack Compose), and `LeakViewModel`.
- **Domain**: Five use cases, the interface `LeakRepository`, and the models.
- **Framework**: `LeakCanaryBridge` implements the repository. It exists twice: with the real code in `src/debug`, and empty in `src/release`.
- The Activity creates the repository, the use cases, and the ViewModel factory. The demo does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["LeakDemoActivity / LeakScreen"] --> VM["LeakViewModel"]
    VM --> UC["Use cases"]
    UC --> Repo["LeakRepository"]
    Bridge["LeakCanaryBridge"] -.->|implements| Repo
    Bridge --> List["Static list (leak)"]
    Bridge --> Check["WeakReference check"]
    Bridge --> LC["LeakCanary AppWatcher"]
    LC --> Note["LeakCanary notification"]
    Bridge -->|Flow| VM
    VM -->|StateFlow| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class LeakDemoActivity
    class LeakViewModelFactory
    class LeakViewModel {
        -MutableStateFlow _uiState
        +StateFlow uiState
        +SharedFlow navigateToMainEvent
        +triggerLeak(Any instance)
        +watchInstance(Any instance, String description)
        +clearLeakedReferences()
        +clearReports()
    }
    class LeakUiState {
        +LeakStatus status
        +List reports
        +boolean isAnalyzing
    }
    class SimulateMemoryLeakUseCase
    class WatchInstanceUseCase
    class MonitorLeakUseCase
    class MonitorStatusUseCase
    class ClearLeakedReferencesUseCase
    class LeakRepository {
        <<interface>>
        +watchInstance(Any instance, String description)
        +simulateLeak(Any instance)
        +clearLeakedReferences()
        +getLeakReports() Flow
        +getStatusUpdates() Flow
    }
    class LeakCanaryBridge {
        -MutableSharedFlow _leakReports
        -MutableSharedFlow _statusUpdates
        -List leakedLeash$
        -estimateObjectSize(Any obj) int
    }
    class LeakReport {
        +String targetClassName
        +String leakTraceShort
        +int retainedHeapByteSize
        +LeakStatus status
    }
    LeakDemoActivity ..> LeakViewModelFactory : creates
    LeakViewModelFactory ..> LeakViewModel : creates
    LeakViewModel --> LeakUiState
    LeakViewModel --> SimulateMemoryLeakUseCase
    LeakViewModel --> WatchInstanceUseCase
    LeakViewModel --> MonitorLeakUseCase
    LeakViewModel --> MonitorStatusUseCase
    LeakViewModel --> ClearLeakedReferencesUseCase
    SimulateMemoryLeakUseCase --> LeakRepository
    WatchInstanceUseCase --> LeakRepository
    MonitorLeakUseCase --> LeakRepository
    MonitorStatusUseCase --> LeakRepository
    ClearLeakedReferencesUseCase --> LeakRepository
    LeakCanaryBridge ..|> LeakRepository
    LeakCanaryBridge ..> LeakReport : creates
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as LeakViewModel
    participant Repo as LeakCanaryBridge
    participant LC as LeakCanary
    User->>VM: triggerLeak(object)
    VM->>VM: show the dialog
    VM->>Repo: simulateLeak(object)
    Repo->>Repo: add the object to the static list
    Repo->>LC: expectWeaklyReachable(object)
    Repo->>Repo: wait 5 s, request a GC, wait 1 s
    alt object still exists
        Repo-->>VM: LEAKED and a LeakReport
    else object was freed
        Repo-->>VM: DESTROYED
    end
    VM->>VM: update the status, close the dialog
```

### 3.5 State Management
- `LeakUiState` is the only state of the screen. The ViewModel updates it from two flows of the repository.
- The dialog is shown while the status is `ALIVE` after a start, and closes with `DESTROYED` or `LEAKED`.
- The static list lives as long as the process. Clear History removes only the reports, not the leaked objects.

### 3.6 Data Design
- **`LeakDummyTarget`**: The object for the test. It has a byte array with a random size of 50 to 500 KB.
- **`LeakReport`**: Class name, a short text, the estimated size, and the status. The size is calculated from the fields of the object. It is not the value of LeakCanary.
- **`LeakConfig`**: Waiting times and values for the estimate.
- **`LeakStatus`**: `ALIVE`, `DESTROYED`, `SUSPECTED`, and `LEAKED`.

---

## 4. Implementation Details

### 4.1 Key Components
- **`LeakDemoActivity`**: Creates the objects and shows the Compose screen.
- **`LeakScreen`**: Shows the buttons, the status, the reports, and the dialog.
- **`LeakViewModel`**: Starts the check and creates the state.
- **`LeakCanaryBridge`**: Keeps the leaked objects, calls LeakCanary, and runs the own check.

### 4.2 Android APIs Used
- LeakCanary 2.14: `AppWatcher.objectWatcher.expectWeaklyReachable()`
- `WeakReference` and `System.gc()`
- Jetpack Compose with Material 3, `StateFlow`, and `SharedFlow`

### 4.3 Permissions & Configuration
- The demo itself needs no permissions.
- `debugImplementation` adds LeakCanary only to debug builds. It starts automatically.
- LeakCanary creates a heap dump when the app has enough retained objects. By default, this is five while the app is visible, and one after it goes to the background.

### 4.4 Lifecycle Handling
- The ViewModel keeps its use cases and the state during a configuration change.
- The coroutine scope of `LeakCanaryBridge` is not canceled. A running check ends by itself.

### 4.5 Error Handling
- If the size cannot be calculated, a fixed value is added.
- `System.gc()` is only a request. If the object is not freed in time, a leak can be reported by mistake.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks with a debug build:
1. Tap Manual Watch (No Leak).
2. Tap Simulate Memory Leak.
3. Press Home after step 2, and wait.
4. Tap Clear History.

### 5.2 Expected Results
1. The dialog closes after about 6 seconds, and the status is `DESTROYED`.
2. The status is `LEAKED`, and a report for `LeakDummyTarget` is added.
3. LeakCanary shows a notification and analyzes the heap.
4. The list is empty.

### 5.3 Known Limitations
- In a release build, both start buttons block the screen: the dialog opens, but the empty `LeakCanaryBridge` never sends a result.
- The report on the screen comes from the own check, not from LeakCanary. The path is a fixed text.
- Leaked objects stay in memory until the user taps Manual Watch or the process ends.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Manage Your App's Memory](https://developer.android.com/topic/performance/memory)
- Related demos: [demo_startup_design.md](demo_startup_design.md), [demo_benchmark_design.md](demo_benchmark_design.md)
