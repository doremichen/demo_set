| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-011 |
| **Title** | Work Manager Legacy 2 Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Work Manager Legacy 2 Demo Design Document

This document outlines the design of the **Work Manager Legacy 2 Demo** screen (`com.adam.app.demoset.workmanager.presentation.DemoWorkManagerMainAct`) in DemoApp. It lets the user pick an image and passes it to `DemoExecuteTaskAct`, which runs the work.

The screen does not use WorkManager itself. The work chain, observation, and cancellation are described in [demo_work_manager_design.md](demo_work_manager_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to use an image chosen by the user as the input of background work.

### 1.2 Scope
- Image selection with the system content picker.
- Passing the image URI to the execution screen.
- Out of scope: running, observing, and cancelling work. See DEMO-SYS-009.

### 1.3 Learning Objectives
- Use the Activity Result API instead of `onActivityResult()`.
- Pass a content URI to another screen.

### 1.4 References
- [Getting a Result from an Activity](https://developer.android.com/training/basics/intents/result)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Open the content picker for images.
- **FR-02**: Show the selected URI in a toast.
- **FR-03**: Open `DemoExecuteTaskAct` with the selected image.
- **FR-04**: Stay on the screen if the user cancels the picker.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not require a storage permission to select an image.

### 2.3 Use Cases
- **UC-01**: Select Image (`onSelectImg()`)

---

## 3. Design

### 3.1 Design Overview
`DemoWorkManagerMainAct` uses View Binding and has no ViewModel, because it holds no state.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoWorkManagerMainAct"] -->|GetContent| Picker["System content picker"]
    Picker -->|image URI| UI
    UI -->|Intent extra| Exec["DemoExecuteTaskAct (DEMO-SYS-009)"]
```

### 3.3 Class Design
```mermaid
classDiagram
    class DemoWorkManagerMainAct {
        -ActivityDemoWorkManagerMainBinding mBinding
        -ActivityResultLauncher mGetContent
        -onSelectImg()
    }
    class DemoExecuteTaskAct
    DemoWorkManagerMainAct --> DemoExecuteTaskAct : starts with image URI
```

### 3.4 Interaction Design
1. **Select**: The button launches the picker with the type `image/*`.
2. **Return**: The callback receives the URI and shows it in a toast.
3. **Forward**: The URI is passed to `DemoExecuteTaskAct` with the key `DemoAppConstants.THE_SELECTED_IMAGE`.

### 3.5 State Design
- The screen has no state of its own.

### 3.6 Data Design
- The image URI is passed as text in the `Intent`. Nothing is persisted.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoWorkManagerMainAct`**: Launches the picker and forwards the result.

### 4.2 Android APIs Used
- `androidx.activity.result.ActivityResultLauncher`
- `ActivityResultContracts.GetContent`

### 4.3 Permissions & Configuration
- No permissions required for the picker.
- This screen is the parent activity of `DemoExecuteTaskAct`, so Up returns here.

### 4.4 Lifecycle Management
- The launcher is registered in `onCreate()`, so a result is delivered even if the activity is created again.

### 4.5 Error Handling
- A cancelled selection returns a null URI and is ignored.

---

## 5. Verification

### 5.1 Test Scenarios
- Select an image, and run the work on the next screen.
- Cancel the picker.
- The module has no automated tests yet.

### 5.2 Expected Results
- The saved image is a blurred copy of the selected image.
- Nothing happens after cancelling.

### 5.3 Known Limitations
- `DemoExecuteTaskAct` keeps showing the built-in image instead of the selected one.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [WorkManager Guide](https://developer.android.com/topic/libraries/architecture/workmanager)
