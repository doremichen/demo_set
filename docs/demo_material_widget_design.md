| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-005 |
| **Title** | Material Widget Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Material Widget Demo Design Document

This document outlines the architecture, design, and implementation details for the **Material Widget Demo** module (`com.adam.app.demoset.material`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates common Material 3 components, and records every action in a log list on the same screen.

### 1.2 Scope
- Show a collapsing toolbar, a slider, cards, buttons, input chips, and filter chips.
- Send the events of these components to a ViewModel with Data Binding.
- Show the events in a log panel at the bottom, and clear them.
- Out of scope: bottom sheets, snackbars, text fields, and theming.

### 1.3 Learning Objectives
- Use Material 3 components in XML.
- Use listener bindings and a Binding Adapter for component events.
- Compare single-selection and multi-selection `ChipGroup`s.
- Combine `CoordinatorLayout`, `AppBarLayout`, and `CollapsingToolbarLayout`.

### 1.4 References
- [Material Components for Android](https://github.com/material-components/material-components-android)
- [Material Design 3](https://m3.material.io/components)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Log the value of the slider while it changes (0 to 100).
- **FR-02**: Log a tap on the execute button.
- **FR-03**: Allow only one selected mode (Debug or Release), and log the selected one.
- **FR-04**: Allow several filters (Sensor, BLE, Network), and log when one is applied or removed.
- **FR-05**: Show the newest log at the top, with a number and a time.
- **FR-06**: Clear the log with a button.
- **FR-07**: Close the screen with the exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep at most 50 log entries.
- **NFR-02**: Update only the changed list items (`DiffUtil`).
- **NFR-03**: Keep the log across configuration changes.
- **NFR-04**: Draw the screen edge to edge, with padding for the system bars.

### 2.3 Use Cases
- **UC-01**: Log Component Event (`ComponentViewModel`)
- **UC-02**: Clear Log (`ComponentViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `MaterialDemoAct` only sets up the screen. The layout connects the components to `ComponentViewModel`.
- `DemoMaterailBindingAdapter` adds two attributes: `onSliderChanged` for the slider and `logEntries` for the list.
- The list uses the shared `LogAdapter` from package `utils`.
- There is no Domain or Data layer, because the log exists only in memory.

### 3.2 Architecture
```mermaid
graph TD
    UI["MaterialDemoAct"] --> VM["ComponentViewModel"]
    Layout["activity_material_demo.xml"] -->|clicks, chip changes| VM
    Slider["Slider"] -->|onSliderChanged| Bind["DemoMaterailBindingAdapter"]
    Bind --> VM
    VM -->|logs| Bind
    Bind -->|logEntries| List["RecyclerView with LogAdapter"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class MaterialDemoAct {
        -ActivityMaterialDemoBinding mBbinding
        #onCreate(Bundle savedInstanceState)
    }
    class ComponentViewModel {
        -MutableLiveData mLogs
        +getLogs() LiveData
        +onCategorySelected(String category, boolean isChecked)
        +onFilterChanged(String filter, boolean isChecked)
        +addLog(String msg)
        +clearLog()
    }
    class DemoMaterailBindingAdapter {
        +setLogEntries(RecyclerView recyclerView, List logEntries)$
        +setOnSliderChanged(Slider slider, OnSliderChangeListener listener)$
    }
    class OnSliderChangeListener {
        <<interface>>
        +onChanged(float value)
    }
    class CompleteCallback {
        -RecyclerView mRecyclerView
        -LogAdapter mAdapter
        +run()
    }
    class LogAdapter
    MaterialDemoAct --> ComponentViewModel : creates and binds
    DemoMaterailBindingAdapter ..> LogAdapter : creates and fills
    DemoMaterailBindingAdapter ..> CompleteCallback : scrolls after update
    DemoMaterailBindingAdapter --> OnSliderChangeListener : calls
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant Layout as activity_material_demo.xml
    participant VM as ComponentViewModel
    participant Bind as DemoMaterailBindingAdapter
    participant List as RecyclerView
    User->>Layout: select a filter chip
    Layout->>VM: onFilterChanged("BLE", true)
    VM->>VM: addLog(): add number and time, limit to 50
    VM->>Bind: logs LiveData
    Bind->>List: submitList()
    List->>List: scroll to the top
```

### 3.5 State Management
- `ComponentViewModel` holds the log list. Each change publishes a new list, so `DiffUtil` can compare the lists.
- The components hold their own state, such as the checked chips and the slider value. The ViewModel does not know it.
- The single-selection group needs a selection (`selectionRequired`), but no chip is selected at first.

### 3.6 Data Design
- A log entry is one text: `number: [HH:mm:ss.SSS] message`.
- The number is the list size before the entry is added.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`MaterialDemoAct`**: Enables edge to edge, sets up the binding, and handles the window insets.
- **`ComponentViewModel`**: Creates the log texts and keeps the list.
- **`DemoMaterailBindingAdapter`**: Creates the `LogAdapter` on the first call, and connects the slider listener.
- **`CompleteCallback`**: Runs after a list update and scrolls to the top.

### 4.2 Android APIs Used
- `AppBarLayout`, `CollapsingToolbarLayout`, and `MaterialToolbar`
- `Slider`, `MaterialButton`, `MaterialCardView`, `Chip`, and `ChipGroup`
- `RecyclerView` with `ListAdapter`
- Data Binding, `ViewModel`, and `LiveData`
- `EdgeToEdge` and `WindowInsetsCompat`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity uses the app theme `Theme.DemoSet`, which is based on Material 3 and has an action bar. The layout adds its own toolbar.

### 4.4 Lifecycle Handling
- The log is kept in the ViewModel, so it is lost only when the screen is closed.
- The binding uses the Activity as lifecycle owner, so the list is updated only while the screen is active.

### 4.5 Error Handling
- `setLogEntries()` ignores a null list.
- `addLog()` creates a new list if the current one is null.
- `onCategorySelected()` ignores the event of the chip that loses its selection.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Move the slider.
2. Tap the execute button.
3. Select Debug, then Release.
4. Select two filters, then remove one.
5. Create more than 50 entries.
6. Tap clear.
7. Scroll the content up.

### 5.2 Expected Results
1. A log entry appears for each value change.
2. "Manual trigger executed." is logged.
3. Only one chip is selected, and each selection is logged once.
4. Both filters can be selected, and all three changes are logged.
5. The oldest entries are removed.
6. The list is empty.
7. The toolbar collapses.

### 5.3 Known Limitations
- The "Toggle System State" row has a normal button. It only writes a log entry and does not toggle anything.
- The screen shows two title bars: the action bar of the theme and the toolbar of the layout.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Chips](https://github.com/material-components/material-components-android/blob/master/docs/components/Chip.md)
- [Sliders](https://github.com/material-components/material-components-android/blob/master/docs/components/Slider.md)
- [Display Content Edge-to-Edge](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
