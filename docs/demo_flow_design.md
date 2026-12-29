| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-008 |
| **Title** | Flow Lab Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Flow Lab Demo Design Document

This document outlines the architecture, design, and implementation details for the **Flow Lab Demo** module (`com.adam.app.demoset.flowlab`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates the difference between `StateFlow` for state and `SharedFlow` for one-time events.

### 1.2 Scope
- Show a counter that is stored in a `StateFlow`.
- Send a one-time toast event through a `SharedFlow`.
- Record all actions in a console-style log.
- Out of scope: Flow operators, cold flows, and Flows from a Repository.

### 1.3 Learning Objectives
- Know when to use `StateFlow` and when to use `SharedFlow`.
- Collect a Flow in Compose with `collectAsState()`.
- Collect events in an Activity with `repeatOnLifecycle()`.
- Expose read-only Flows from a ViewModel.

### 1.4 References
- [StateFlow and SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow)
- [Kotlin Flows on Android](https://developer.android.com/kotlin/flow)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Increase the counter when the increment button is tapped.
- **FR-02**: Show a toast when the event button is tapped.
- **FR-03**: Log each action with a time, and scroll to the newest entry.
- **FR-04**: Clear the log with a button, and log this action.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the counter and the log across configuration changes.
- **NFR-02**: Do not show an old toast again after a configuration change.
- **NFR-03**: Collect events only while the screen is at least started.

### 2.3 Use Cases
- **UC-01**: Increase Counter (`FlowLabViewModel`)
- **UC-02**: Trigger Event (`FlowLabViewModel`)
- **UC-03**: Clear Log (`FlowLabViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `FlowLabActivity`, the composable `FlowLabScreen`, and `FlowLabViewModel`.
- The screen collects the two `StateFlow`s: counter and log.
- The Activity collects the `SharedFlow`, because a toast is not part of the UI state.
- There is no Domain or Data layer.

### 3.2 Architecture
```mermaid
graph TD
    Act["FlowLabActivity"] --> Screen["FlowLabScreen"]
    Screen -->|events| VM["FlowLabViewModel"]
    VM -->|StateFlow: counterState, logs| Screen
    VM -->|SharedFlow: toastEvent| Act
    Act --> Toast["Toast"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class FlowLabActivity {
        -FlowLabViewModel viewModel
        #onCreate(Bundle savedInstanceState)
    }
    class FlowLabScreen {
        <<composable>>
    }
    class FlowLabViewModel {
        -MutableStateFlow _counterState
        -MutableSharedFlow _toastEvent
        -MutableStateFlow _logs
        +StateFlow counterState
        +SharedFlow toastEvent
        +StateFlow logs
        +addLog(String log)
        +incrementCounter()
        +triggerEvent()
        +clearLog()
    }
    FlowLabActivity ..> FlowLabScreen : sets as content
    FlowLabActivity --> FlowLabViewModel : collects toastEvent
    FlowLabScreen --> FlowLabViewModel : collects state, sends events
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant Screen as FlowLabScreen
    participant VM as FlowLabViewModel
    participant Act as FlowLabActivity
    User->>Screen: tap increment
    Screen->>VM: incrementCounter()
    VM->>Screen: counterState
    User->>Screen: tap trigger event
    Screen->>VM: triggerEvent()
    VM->>Act: toastEvent with the current time
    Act->>User: toast
    Act->>VM: addLog()
    VM->>Screen: logs
```

### 3.5 State Management

| Flow | Type | Behavior |
| :--- | :--- | :--- |
| `counterState` | `StateFlow<Int>` | Always has a value. A new collector gets the current value at once. |
| `logs` | `StateFlow<List<String>>` | Same as above. Each change publishes a new list. |
| `toastEvent` | `SharedFlow<Long>` | No replay. A new collector does not get old events. An event without a collector is lost. |

### 3.6 Data Design
- The toast event carries the current time in milliseconds.
- A log entry is one text: `[HH:mm:ss.SSS] message`.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`FlowLabActivity`**: Collects the toast event and hosts the screen.
- **`FlowLabScreen`**: Shows the counter, the buttons, and the log.
- **`FlowLabViewModel`**: Holds the private mutable Flows and exposes them as read-only.
- **`FlowLabDimens`**: Holds the sizes.

### 4.2 Android APIs Used
- `MutableStateFlow`, `MutableSharedFlow`, `asStateFlow()`, and `asSharedFlow()`
- `repeatOnLifecycle()`, `lifecycleScope`, and `viewModelScope`
- Compose: `collectAsState()`, `LazyColumn`, `LaunchedEffect`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.

### 4.4 Lifecycle Handling
- `repeatOnLifecycle(STARTED)` stops collecting events when the screen is stopped, and starts again later.
- `triggerEvent()` emits in `viewModelScope`, so the work is canceled when the ViewModel is cleared.

### 4.5 Error Handling
- There are no operations that can fail.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Tap increment three times.
2. Tap trigger event.
3. Change the system theme.
4. Tap clear.

### 5.2 Expected Results
1. The counter shows 3, and three entries are logged.
2. One toast is shown. The trigger and the received event are both logged.
3. The counter and the log are kept, and no toast is shown.
4. The log contains only the "Clear log" entry.

### 5.3 Known Limitations
- The demo does not show Flow operators, such as `map` or `combine`.
- The toast shows the time as raw milliseconds.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Lifecycle-Aware Coroutines](https://developer.android.com/topic/libraries/architecture/coroutines)
- Related demo: [demo_compose_ui_design.md](demo_compose_ui_design.md)
