| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-010 |
| **Title** | Work Manager Legacy 1 Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Work Manager Legacy 1 Demo Design Document

This document outlines the design of the **Work Manager Legacy 1 Demo** screen (`com.adam.app.demoset.workmanager.presentation.DemoWorkMangerAct`) in DemoApp. It runs the blur chain with one button and then opens the blurred file. The screen keeps the older one-button flow, but it uses the same WorkManager code as DEMO-SYS-009.

The shared ViewModel, UseCases, repository, and workers are described in [demo_work_manager_design.md](demo_work_manager_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates the smallest user flow for a work chain: start the work, wait for it, and open the result.

### 1.2 Scope
- Fixed blur level 1 with the built-in image.
- One button that starts the work or shows the result.
- Opening an app file in another app with `FileProvider`.
- Out of scope: blur level selection, progress display, and cancellation. See DEMO-SYS-009.

### 1.3 Learning Objectives
- Start chained work and react to its result.
- Share a private file through `FileProvider`.

### 1.4 References
- [Chaining Work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/chain-work)
- [FileProvider Reference](https://developer.android.com/reference/androidx/core/content/FileProvider)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Start the blur chain with level 1 when the button is tapped.
- **FR-02**: Change the button to "Show" when the chain succeeds.
- **FR-03**: Open the blurred file in an image viewer when the button is tapped again.
- **FR-04**: Show a toast if the file no longer exists.

### 2.2 Non-Functional Requirements
- **NFR-01**: Share the file with a `content://` URI and temporary read permission.

### 2.3 Use Cases
- **UC-01**: Apply Blur (`ApplyBlurUseCase`)
- **UC-02**: Observe Work (`GetWorkInfosUseCase`)

---

## 3. Design

### 3.1 Design Overview
`DemoWorkMangerAct` uses View Binding and creates its own `WorkManagerViewModel`. It reads the path of the blurred file from `Utils.sImagePath`, which `BlurWorker` sets indirectly when it writes the file.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoWorkMangerAct"] --> VM["WorkManagerViewModel"]
    VM --> Shared["Shared layers (DEMO-SYS-009)"]
    Shared -->|sets| Path["Utils.sImagePath"]
    Path --> UI
    UI -->|FileProvider URI| Viewer["Image viewer app"]
```

### 3.3 Class Design
```mermaid
classDiagram
    class DemoWorkMangerAct {
        -ActivityDemoWorkMangerBinding mBinding
        -WorkManagerViewModel mViewModel
        -boolean mIsShowImage
        +onMyWork(View v)
        -showImage()
    }
    class WorkManagerViewModel {
        +getWorkInfo() LiveData
        +applyBlur(int level)
    }
    DemoWorkMangerAct --> WorkManagerViewModel : observes
```

### 3.4 Interaction Design
1. **First Tap**: `onMyWork()` starts the chain and sets `mIsShowImage`.
2. **Finish**: When the save step succeeds, the button text changes to "Show".
3. **Second Tap**: `showImage()` opens the file, the button text returns to "Test", and `mIsShowImage` is cleared.

### 3.5 State Design

| `mIsShowImage` | Next tap |
| :--- | :--- |
| false | Starts the work |
| true | Opens the image |

The flag changes on each tap and does not depend on the state of the work.

### 3.6 Data Design
- `Utils.sImagePath` holds the path of the last blurred file in memory only.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoWorkMangerAct`**: Starts the work, observes the result, and opens the file.

### 4.2 Android APIs Used
- `androidx.core.content.FileProvider`
- `android.content.Intent.ACTION_VIEW`
- WorkManager APIs through the shared layers

### 4.3 Permissions & Configuration
- `FileProvider` with the authority `DemoAppConstants.AUTHORITY_FILE_PROVIDER` shares the folder `blur_filter_outputs`.
- Status notifications need `POST_NOTIFICATIONS` (API 33+).

### 4.4 Lifecycle Management
- The work continues when the screen is closed.
- `mIsShowImage` is lost when the activity is created again.

### 4.5 Error Handling
- If no path is known, tapping "Show" does nothing. If the file is missing, a toast is shown.

---

## 5. Verification

### 5.1 Test Scenarios
- Tap the button, wait until it changes to "Show", and tap it again.
- The module has no automated tests yet.

### 5.2 Expected Results
- The blurred image opens in an image viewer.

### 5.3 Known Limitations
- The image on the screen is always the built-in one. It does not show the result.
- The work name and tag are shared with DEMO-SYS-009.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [WorkManager Guide](https://developer.android.com/topic/libraries/architecture/workmanager)
