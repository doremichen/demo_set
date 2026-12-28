| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-008 |
| **Title** | System UI Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# System UI Demo Design Document

This document outlines the architecture, design, and implementation details for the **System UI Demo** module (`com.adam.app.demoset.systemUI`) in DemoApp. It hides and shows the system bars and switches the appearance of their icons with `WindowInsetsControllerCompat`.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to control the status bar and navigation bar, enter immersive mode, and keep content clear of the system bars.

### 1.2 Scope
- Immersive mode: hide the system bars and the action bar, and show the bars temporarily on swipe.
- Low light mode: a simulation that only switches the system bar icons to dark. It does not dim the screen or the bars.
- Window insets applied to the layout.
- Out of scope: changing the color of the system bars.

### 1.3 Learning Objectives
- Learn how to use `WindowInsetsControllerCompat` instead of the deprecated system UI flags.
- Understand transient bars in immersive mode.
- Model the UI state in a UseCase and apply it in the View.

### 1.4 References
- [Hide System Bars for Immersive Mode](https://developer.android.com/develop/ui/views/layout/immersive)
- [Display Content Edge-to-Edge](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Toggle immersive mode, which hides the status bar, navigation bar, and action bar.
- **FR-02**: Show the hidden bars temporarily when the user swipes from the edge.
- **FR-03**: Toggle low light mode, which switches the system bar icons to dark.
- **FR-04**: Show the current mode as text with its own color, and update the button labels.
- **FR-05**: Close the screen with the exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the layout clear of the system bars.
- **NFR-02**: Dependency Injection via Hilt.
- **NFR-03**: Reactive state management via `LiveData` and Data Binding.

### 2.3 Use Cases
- **UC-01**: Toggle Mode (`ToggleSystemUIModeUseCase`) - calculates the next state from the current state and the pressed button.

---

## 3. Design

### 3.1 Design Overview
- **Domain**: `SystemUIStatus` holds the state, and `ToggleSystemUIModeUseCase` calculates the next one. Both use resource IDs for text and colors.
- **Presentation**: `SystemUIViewModel` exposes the state. `DemoSysUIAct` applies it to the window.
- There is no repository layer, because no data is stored.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoSysUIAct"] --> VM["SystemUIViewModel"]
    VM --> UC["ToggleSystemUIModeUseCase"]
    UC --> Status["SystemUIStatus"]
    Status -->|LiveData| UI
    UI --> WIC["WindowInsetsControllerCompat"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoSysUIAct {
        -ActivityDemoSysUiBinding mBinding
        -SystemUIViewModel mViewModel
        #onCreate(Bundle savedInstanceState)
        -applySystemUIState(boolean isLowProfile, boolean isImmersive)
    }
    class SystemUIViewModel {
        -ToggleSystemUIModeUseCase mToggleUseCase
        -MutableLiveData mUiStatus
        -MutableLiveData mExitEvent
        +getUiStatus() LiveData
        +getExitEvent() LiveData
        +onDimClicked()
        +onHideClicked()
        +onExitClicked()
    }
    class ToggleSystemUIModeUseCase {
        +execute(boolean isLowProfile, boolean isImmersive, boolean toggleDim, boolean toggleHide, String normalMsg, String lowLightMsg, String immersiveMsg) SystemUIStatus
    }
    class SystemUIStatus {
        -boolean mIsLowProfile
        -boolean mIsImmersive
        -String mMessage
        -int mColorAttr
        -int mDimBtnTextRes
        -int mHideBtnTextRes
    }

    DemoSysUIAct --> SystemUIViewModel : observes
    SystemUIViewModel --> ToggleSystemUIModeUseCase : uses
    SystemUIViewModel --> SystemUIStatus : holds
    ToggleSystemUIModeUseCase --> SystemUIStatus : creates
```

### 3.4 Interaction Design
1. **Press Button**: The dim or hide button calls `onDimClicked()` or `onHideClicked()`.
2. **Calculate**: `ToggleSystemUIModeUseCase` flips the matching flag and returns a new `SystemUIStatus`.
3. **Render**: Data Binding updates the text, its color, and the button labels.
4. **Apply**: `DemoSysUIAct` calls `applySystemUIState()` to hide or show the bars and set the icon appearance.

### 3.5 State Design

| `mIsImmersive` | `mIsLowProfile` | Mode shown | System bars |
| :--- | :--- | :--- | :--- |
| false | false | Standard | Visible, light icons |
| false | true | Low light | Visible, dark icons |
| true | any | Immersive | Hidden |

The two flags are independent. Low light mode can be toggled during immersive mode, but the change is visible only after leaving it.

### 3.6 Data Design
- `SystemUIStatus` is an immutable snapshot, kept in memory by `SystemUIViewModel`. Nothing is persisted.

---

## 4. Implementation

### 4.1 Key Components
- **`ToggleSystemUIModeUseCase`**: Decides the next flags, text, color, and button labels.
- **`SystemUIViewModel`**: Holds the state and handles the buttons.
- **`DemoSysUIAct`**: Applies the state to the window.

### 4.2 Android APIs Used
- `androidx.core.view.WindowInsetsControllerCompat`
- `androidx.core.view.WindowCompat` and `WindowInsetsCompat`
- `androidx.core.view.ViewCompat`
- `UIUtils.applySystemBarInsets()` for the layout insets

### 4.3 Permissions & Configuration
- No permissions required.

### 4.4 Lifecycle Management
- The state survives configuration changes in the ViewModel and is applied again to the new window.
- The changes affect only the window of this screen.

### 4.5 Error Handling
- If the insets controller is not available, the state is not applied to the window.

---

## 5. Verification

### 5.1 Test Scenarios
- Toggle immersive mode on, swipe from the edge, and toggle it off.
- Toggle low light mode on and off.
- Repeat both in light and dark theme.
- The module has no automated tests yet.

### 5.2 Expected Results
- The bars hide, appear temporarily on swipe, and return.
- The status text and button labels match the current mode.

### 5.3 Known Limitations
- Low light mode is only a simulation based on icon appearance.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [WindowInsetsControllerCompat Reference](https://developer.android.com/reference/androidx/core/view/WindowInsetsControllerCompat)
