| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-007 |
| **Title** | Compose UI Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Compose UI Demo Design Document

This document outlines the architecture, design, and implementation details for the **Compose UI Demo** module (`com.adam.app.demoset.composeui`) in DemoApp. The screen looks like a service monitor, but the service is only simulated.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to build a complete screen with Jetpack Compose and one immutable UI state.

### 1.2 Scope
- Show the state of a simulated service: running and bound.
- Change the state with four buttons, and log each action.
- Change the layout on wide screens.
- Use Material 3 with dynamic colors.
- Out of scope: starting or binding a real Android Service, and navigation in Compose.

### 1.3 Learning Objectives
- Build a screen from small composable functions.
- Follow Unidirectional Data Flow: events go up to the ViewModel, and state comes down.
- Use stable keys in a `LazyColumn`.
- Animate a color and draw with `Canvas` in Compose.

### 1.4 References
- [Jetpack Compose](https://developer.android.com/develop/ui/compose)
- [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show whether the simulated service is running and bound.
- **FR-02**: Change the state with the Start, Stop, Bind, and Unbind buttons.
- **FR-03**: Add a log entry at the top for each tap, and scroll to it.
- **FR-04**: Show each status with a colored dot and text, and animate the color change.
- **FR-05**: Use two columns when the width is more than 600dp, otherwise one column.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the state across configuration changes.
- **NFR-02**: Use dynamic colors on API 31 and later.
- **NFR-03**: Keep sizes in one place (`DemoComposeDimens`) and texts in `strings.xml`.

### 2.3 Use Cases
- **UC-01**: Start or Stop Service (`DemoComposeViewModel`, simulated)
- **UC-02**: Bind or Unbind Service (`DemoComposeViewModel`, simulated)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoComposeAct` hosts the screen, and `DemoComposeViewModel` holds the state.
- `DemoUiState` is one immutable data class with everything the screen shows.
- The screen is split into sections. `StatusSection` and `LogSection` receive only the state. `ControlSection` receives the ViewModel to send events.
- There is no Domain or Data layer, because the service is simulated.

### 3.2 Architecture
```mermaid
graph TD
    Act["DemoComposeAct"] --> Theme["DemoAppTheme"]
    Theme --> Screen["DemoComposeScreen"]
    Screen --> Info["InstructionSection"]
    Screen --> Status["StatusSection"]
    Screen --> Log["LogSection"]
    Screen --> Control["ControlSection"]
    Status --> Row["StatusRow"]
    Control -->|events| VM["DemoComposeViewModel"]
    VM -->|uiState| Screen
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoComposeAct {
        #onCreate(Bundle savedInstanceState)
    }
    class DemoComposeScreen {
        <<composable>>
    }
    class DemoComposeViewModel {
        -MutableStateFlow _uiState
        +StateFlow uiState
        +startService()
        +stopService()
        +bindService()
        +unbindService()
        -addLog(int resId)
        -update(Function block)
    }
    class DemoUiState {
        <<data>>
        +boolean isServiceRunning
        +boolean isBound
        +List logs
    }
    class LogEntry {
        <<data>>
        +long id
        +int resId
    }
    DemoComposeAct ..> DemoComposeScreen : sets as content
    DemoComposeScreen --> DemoComposeViewModel : collects state, sends events
    DemoComposeViewModel --> DemoUiState : publishes
    DemoUiState *-- LogEntry : contains
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as ControlSection
    participant VM as DemoComposeViewModel
    participant Screen as DemoComposeScreen
    User->>UI: tap Start
    UI->>VM: startService()
    VM->>VM: copy the state with isServiceRunning = true
    VM->>VM: addLog()
    VM->>Screen: new DemoUiState
    Screen->>Screen: recompose the changed parts
    Screen->>User: new color, new log entry at the top
```

### 3.5 State Management
- `uiState` is a `StateFlow`. The screen reads it with `collectAsState()`.
- Each change creates a new `DemoUiState` with `copy()`. The state is never changed in place.
- The scroll position is UI state, so the screen keeps it with `rememberLazyListState()`.

### 3.6 Data Design
- `LogEntry` stores a string resource ID, not a text, so the log follows the current language.
- The entry ID is `System.nanoTime()`. It is the stable key in the list.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoComposeAct`**: A `ComponentActivity` that calls `setContent()`.
- **`DemoAppTheme`**: Chooses the dynamic color scheme on API 31+, otherwise the default one.
- **`DemoComposeScreen`**: Collects the state and chooses the layout with `BoxWithConstraints`.
- **`StatusRow`**: Draws the dot with `Canvas` and animates its color with `animateColorAsState()`.
- **`booleanText`**: Returns the text for true or false.

### 4.2 Android APIs Used
- Compose: `Scaffold`, `TopAppBar`, `LazyColumn`, `BoxWithConstraints`, `Canvas`, `LaunchedEffect`
- Material 3: `dynamicLightColorScheme()` and `dynamicDarkColorScheme()`
- `ViewModel`, `StateFlow`, and `viewModel()`

### 4.3 Permissions & Configuration
- No permissions are needed.
- Compose is enabled in `app/build.gradle`, and its library versions come from the Compose BOM.
- The Activity is not exported.

### 4.4 Lifecycle Handling
- The ViewModel keeps the state across configuration changes.
- `LaunchedEffect` runs again when the number of log entries changes, and scrolls to the top.

### 4.5 Error Handling
- There are no operations that can fail. Invalid orders, such as Bind before Start, are allowed.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen.
2. Tap Start, then Stop.
3. Tap Bind, then Unbind.
4. Change the system theme.
5. Open the screen on a display wider than 600dp.

### 5.2 Expected Results
1. Both states are false, and the log is empty.
2. The running state changes with a color animation, and two entries are logged.
3. The bound state changes in the same way.
4. The states and the log are kept.
5. The log is shown in a second column.

### 5.3 Known Limitations
- The service is simulated. The buttons only change two flags.
- Before API 31, the screen has no dark theme.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Material Design 3 in Compose](https://developer.android.com/develop/ui/compose/designsystems/material3)
- [Lists and Grids](https://developer.android.com/develop/ui/compose/lists)
- Related demo with a real Service: [demo_service_design.md](demo_service_design.md)
