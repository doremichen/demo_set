| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-001 |
| **Title** | HandlerThread Demo |
| **Category** | System |
| **Status** | Draft |

# HandlerThread Demo Design Document

This document outlines the architecture, design, and implementation details for the **HandlerThread Demo** module (`com.adam.app.demoset.myHandlerThread`) in DemoApp. It showcases background threading in Android using `HandlerThread`, `Handler`, and `Runnable`, structured with Clean Architecture, MVVM, Hilt, and the Enum-based UseCase pattern (`[RULE-PAT-01]`).

---

## 1. Overview

### 1.1 Purpose
The HandlerThread Demo demonstrates how to perform periodic background tasks off the main thread using Android's `HandlerThread` and `Handler` mechanism. It provides a clean reactive interface bridging background worker callbacks to UI `LiveData` via Clean Architecture and MVVM.

### 1.2 Scope
- Dedicated background worker thread management (`HandlerThread`).
- Looper initialization and task posting (`Handler.post()` and `Handler.postDelayed()`).
- Task execution control (start, execute, cancel, quit).
- Highly cohesive Enum-based UseCase pattern (`HandlerThreadUseCase` with `Action` enum).
- Dependency Injection using Dagger Hilt.

### 1.3 Learning Objectives
- Master the lifecycle and mechanics of `HandlerThread` and `Looper`.
- Understand thread safety and communication between background threads and UI threads using `LiveData`.
- Implement clean architectural separation for background thread wrappers.

### 1.4 References
- [Android HandlerThread Documentation](https://developer.android.com/reference/android/os/HandlerThread)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Initialize and start a background worker thread (`HandlerThread`) upon entering the demo activity.
- **FR-02**: Execute periodic counter tasks on the background thread every 1 second.
- **FR-03**: Cancel or pause ongoing tasks safely by removing callbacks from the Handler queue (`Handler.removeCallbacks()`).
- **FR-04**: Quit and clean up the background thread when leaving the demo activity (`HandlerThread.quit()`).
- **FR-05**: Update UI reactively with the current counter value and active status via `LiveData`.

### 2.2 Non-Functional Requirements
- **NFR-01**: Strict adherence to Clean Architecture layers (Domain, Application, Infrastructure/Data, Presentation).
- **NFR-02**: Implementation of `[RULE-PAT-01]` (Highly Cohesive Enum-based UseCase).
- **NFR-03**: Thread-safe state emission via `MutableLiveData` and `postValue()`.

### 2.3 Use Cases
- **UC-01**: Start Worker Thread (`Action.START`)
- **UC-02**: Quit Worker Thread (`Action.QUIT`)
- **UC-03**: Execute Periodic Task (`Action.EXECUTE`)
- **UC-04**: Cancel Periodic Task (`Action.CANCEL`)
- **UC-05**: Observe Work Data (`Action.GET_WORK_DATA`)
- **UC-06**: Observe Active State (`Action.GET_ACTIVE_STATE`)

---

## 3. Design

### 3.1 Design Overview
The module follows a strict Clean Architecture layout:
- **Domain Layer**: Contains pure domain models (`WorkData`) and repository interfaces (`IHandlerThreadRepository`).
- **Application Layer**: Contains the highly cohesive enum-based UseCase (`HandlerThreadUseCase`).
- **Data Layer**: Contains repository implementation (`HandlerThreadRepositoryImpl`) and the underlying worker thread (`MyHandlerThread` extending `HandlerThread`).
- **Presentation Layer**: Contains `DemoMyHandlerThreadAct` and `MyHandlerThreadViewModel`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoMyHandlerThreadAct"] --> VM["MyHandlerThreadViewModel"]
    VM --> UC["HandlerThreadUseCase"]
    UC --> Repo["IHandlerThreadRepository"]
    Repo --> Impl["HandlerThreadRepositoryImpl"]
    Impl --> Worker["MyHandlerThread"]
    Worker --> Task["WorkTask Runnable"]
    Worker --> Entity["WorkData"]
    Worker --> CB["TaskCallback"]
    CB --> Impl
    Impl --> VM
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoMyHandlerThreadAct {
        -ActivityDemoMyHandlerThreadBinding mBinding
        -MyHandlerThreadViewModel mViewModel
        #onCreate(Bundle savedInstanceState)
    }
    class MyHandlerThreadViewModel {
        -HandlerThreadUseCase mUseCase
        +executeTask()
        +cancelTask()
    }
    class HandlerThreadUseCase {
        -IHandlerThreadRepository mRepository
        +execute(Action action, Object data) T
    }
    class Action {
        <<enumeration>>
        START
        QUIT
        EXECUTE
        CANCEL
        GET_WORK_DATA
        GET_ACTIVE_STATE
    }
    class WorkData {
        -int mCounter
        +getCounter() int
    }
    class IHandlerThreadRepository {
        <<interface>>
        +start()
        +quit()
        +executeTask()
        +cancelTask()
        +getWorkData() LiveData
        +getTaskActiveState() LiveData
    }
    class HandlerThreadRepositoryImpl {
        -MyHandlerThread mWorkerThread
        +start()
        +quit()
    }
    class MyHandlerThread {
        -Handler mHandler
        -WorkTask mTask
        +executeTask()
        +cancelTask()
    }

    IHandlerThreadRepository <|.. HandlerThreadRepositoryImpl : implements
    IHandlerThreadRepository <-- HandlerThreadUseCase : orchestrates
    HandlerThreadUseCase <-- MyHandlerThreadViewModel : invokes
    MyHandlerThreadViewModel <-- DemoMyHandlerThreadAct : observes
    HandlerThreadRepositoryImpl --> MyHandlerThread : wraps
    MyHandlerThread --> WorkData : updates
    Action <-- HandlerThreadUseCase : uses
```

### 3.4 Interaction Design
1. **Activity Initialization**: `DemoMyHandlerThreadAct` creates `MyHandlerThreadViewModel`, which invokes `Action.START` via `HandlerThreadUseCase`.
2. **Thread Startup**: `HandlerThreadRepositoryImpl` starts `MyHandlerThread`. `onLooperPrepared()` initializes the `Handler`.
3. **Task Execution**: User clicks start; ViewModel invokes `Action.EXECUTE`. `MyHandlerThread` posts `WorkTask` to its `Handler`.
4. **Periodic Emitting**: `WorkTask` increments `WorkData`, invokes callback on repository, and reposts itself with `postDelayed()` every 1 second.
5. **Task Cancellation**: User clicks cancel; ViewModel invokes `Action.CANCEL`. `MyHandlerThread` removes pending callbacks and updates active state.
6. **Activity Destruction**: Activity lifecycle triggers `Action.QUIT` to terminate the thread and release resources.

### 3.5 State Design
- **Inactive State**: Thread not running or task idle (`mIsActive = false`, counter = 0).
- **Active State**: Thread running and task posting periodic updates (`mIsActive = true`, counter incrementing).

### 3.6 Data Design
- `WorkData`: Immutable/mutable container holding the counter value (`AtomicInteger` / `int`). Emitted reactively through `LiveData<WorkData>`.

---

## 4. Implementation

### 4.1 Key Components
- **`MyHandlerThread`**: Extends `HandlerThread`, manages `Handler`, `WorkTask` runnable, and callback interface.
- **`HandlerThreadRepositoryImpl`**: Implements repository contract and `TaskCallback`, mapping thread callbacks to `LiveData`.
- **`HandlerThreadUseCase`**: Enum-based UseCase implementing `[RULE-PAT-01]`.
- **`MyHandlerThreadViewModel`**: Hilt ViewModel bridging UI actions to UseCase and exposing LiveData.
- **`DemoMyHandlerThreadAct`**: Activity handling ViewBinding and observation.

### 4.2 Android APIs Used
- `android.os.HandlerThread`
- `android.os.Handler`
- `android.os.Looper`

### 4.3 Permissions & Configuration
- No special permissions required. Standard background thread demo.

### 4.4 Lifecycle Management
- Thread started in `onResume()` / `onCreate()` and quit in `onDestroy()` to prevent thread leaks.

### 4.5 Error Handling
- Safe checks on `mHandler != null` and cancellation flags (`AtomicBoolean`) to prevent posting to dead loopers.

---

## 5. Verification

### 5.1 Test Scenarios
- **Unit Tests**:
  - Verify `HandlerThreadUseCase` action handling.
  - Verify repository and thread task scheduling/cancellation logic.
- **Manual Verification**:
  - Launch HandlerThread Demo from Demoset.
  - Tap "Execute" and verify counter increments every second.
  - Tap "Cancel" and verify counter pauses.
  - Exit activity and verify thread quits cleanly.

### 5.2 Expected Results
- Counter increments reliably on background thread without janking UI.
- Clean start and stop behavior without memory or thread leaks.

### 5.3 Known Limitations
- Background thread lifecycle tied to activity lifecycle.

---

## 6. References
- [Processes and Threads Overview](https://developer.android.com/guide/components/processes-and-threads)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)
