| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-009 |
| **Title** | Work Manager Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Work Manager Demo Design Document

This document outlines the architecture, design, and implementation details for the **Work Manager Demo** module (`com.adam.app.demoset.workmanager`) in DemoApp. It blurs an image with a chain of WorkManager tasks and saves the result to the gallery.

The package is shared by three demos. This document describes the shared layers. The other two documents describe only their own screens:
- [demo_work_manager_legacy_1_design.md](demo_work_manager_legacy_1_design.md) (DEMO-SYS-010)
- [demo_work_manager_legacy_2_design.md](demo_work_manager_legacy_2_design.md) (DEMO-SYS-011)

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to run a chain of background tasks with Jetpack WorkManager, pass data between them, observe the result, and cancel them.

### 1.2 Scope
- Unique work chain: cleanup, one or more blur steps, and save.
- Data passed between workers.
- Observation of the last step by tag.
- Cancellation by unique work name.
- Out of scope: periodic work, and effective constraints. The save request sets `setRequiresCharging(false)`, which does not restrict anything.

### 1.3 Learning Objectives
- Build a chain with `beginUniqueWork()` and `then()`.
- Pass a result from one worker to the next with `Data`.
- Observe `WorkInfo` as `LiveData`.

### 1.4 References
- [WorkManager Guide](https://developer.android.com/topic/libraries/architecture/workmanager)
- [Chaining Work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/chain-work)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Select one of three blur levels.
- **FR-02**: Start the work chain. The blur step runs once per level.
- **FR-03**: Replace a running chain when a new one starts.
- **FR-04**: Show the progress bar and cancel button while the work is not finished.
- **FR-05**: Cancel the running chain.
- **FR-06**: Offer a button to view the saved image after success.
- **FR-07**: Use the image passed by the calling screen, or a built-in image if there is none.
- **FR-08**: Post a status notification for each step.

### 2.2 Non-Functional Requirements
- **NFR-01**: Image processing must run off the main thread.
- **NFR-02**: Dependency Injection via Hilt.
- **NFR-03**: ViewModels access WorkManager only through UseCases.

### 2.3 Use Cases
- **UC-01**: Apply Blur (`ApplyBlurUseCase`)
- **UC-02**: Cancel Work (`CancelWorkUseCase`)
- **UC-03**: Observe Work (`GetWorkInfosUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Domain**: Three UseCases and the `WorkManagerRepository` interface. The interface uses `Uri`, `LiveData`, and `WorkInfo` from Android.
- **Data**: `WorkManagerRepositoryImpl` builds the chain. The workers do the image processing.
- **Presentation**: `DemoExecuteTaskAct` and `WorkManagerViewModel`. DEMO-SYS-010 uses the same ViewModel class.
- **DI**: `WorkManagerModule` binds the repository.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoExecuteTaskAct"] --> VM["WorkManagerViewModel"]
    VM --> UC["ApplyBlur / CancelWork / GetWorkInfos UseCase"]
    UC --> Repo["WorkManagerRepository"]
    Repo --> Impl["WorkManagerRepositoryImpl"]
    Impl --> WM["WorkManager"]
    WM --> C["CleanupWorker"]
    C --> B["BlurWorker (1 to 3 times)"]
    B --> S["SaveToFileWorker"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoExecuteTaskAct {
        -WorkManagerViewModel mViewModel
        -ActivityDemoExecuteTaskBinding mBinding
        -updateButtonVisibility(boolean isProcessing)
        -getBlurLevel() int
    }
    class WorkManagerViewModel {
        -ApplyBlurUseCase mApplyBlurUseCase
        -CancelWorkUseCase mCancelWorkUseCase
        -GetWorkInfosUseCase mGetWorkInfosUseCase
        -LiveData mSaveWorkInfo
        -MutableLiveData mOutputUri
        -Uri mImageUri
        +updateImgUri(Uri imgUri)
        +getWorkInfo() LiveData
        +getOutputUri() LiveData
        +setOutputUri(String outputUri)
        +applyBlur(int level)
        +cancelWork()
    }
    class ApplyBlurUseCase {
        +execute(Uri imageUri, int blurLevel)
    }
    class CancelWorkUseCase {
        +execute()
    }
    class GetWorkInfosUseCase {
        +execute(String tag) LiveData
    }
    class WorkManagerRepository {
        <<interface>>
        +applyBlur(Uri imageUri, int blurLevel)
        +cancelWork()
        +getWorkInfosByTag(String tag) LiveData
        +pruneWork()
    }
    class WorkManagerRepositoryImpl {
        -WorkManager mWorkManager
        -createInputDataForUri(Uri imageUri) Data
    }
    class CleanupWorker {
        +doWork() Result
    }
    class BlurWorker {
        +doWork() Result
    }
    class SaveToFileWorker {
        +doWork() Result
    }

    DemoExecuteTaskAct --> WorkManagerViewModel : observes
    WorkManagerViewModel --> ApplyBlurUseCase : uses
    WorkManagerViewModel --> CancelWorkUseCase : uses
    WorkManagerViewModel --> GetWorkInfosUseCase : uses
    ApplyBlurUseCase --> WorkManagerRepository : uses
    CancelWorkUseCase --> WorkManagerRepository : uses
    GetWorkInfosUseCase --> WorkManagerRepository : uses
    WorkManagerRepository <|.. WorkManagerRepositoryImpl : implements
    WorkManagerRepositoryImpl --> CleanupWorker : enqueues
    WorkManagerRepositoryImpl --> BlurWorker : enqueues
    WorkManagerRepositoryImpl --> SaveToFileWorker : enqueues
```

### 3.4 Interaction Design
1. **Start**: The user selects a level and taps the execute button.
2. **Enqueue**: `WorkManagerRepositoryImpl` enqueues the chain as unique work with the policy `REPLACE`.
3. **Cleanup**: `CleanupWorker` deletes old PNG files from the output folder.
4. **Blur**: The first `BlurWorker` reads the selected image. Each later one reads the output of the previous step.
5. **Save**: `SaveToFileWorker` saves the last image to the gallery and returns its URI.
6. **Observe**: `DemoExecuteTaskAct` observes the save step by its tag, updates the buttons, and stores the output URI.

### 3.5 State Design

| State of the save step | Progress bar and cancel | Execute button |
| :--- | :--- | :--- |
| Blocked, enqueued, or running | Visible | Hidden |
| Succeeded, failed, or cancelled | Hidden | Visible |

The result button is visible when an output URI is known.

### 3.6 Data Design

| Item | Value |
| :--- | :--- |
| Unique work name | `DemoAppConstants.IMAGE_MANIPULATION_WORK_NAME` |
| Tag of the save step | `DemoAppConstants.TAG_IMG_OUTPUT` |
| Data key for the image URI | `DemoAppConstants.THE_SELECTED_IMAGE` |
| Temporary files | PNG files in `blur_filter_outputs` in the app files directory |
| Final image | Gallery, through `MediaStore` |

---

## 4. Implementation

### 4.1 Key Components
- **`WorkManagerRepositoryImpl`**: Builds, enqueues, cancels, and queries the work.
- **`CleanupWorker`**, **`BlurWorker`**, **`SaveToFileWorker`**: The three steps. Each waits 3 seconds so that the progress is visible.
- **`WorkManagerViewModel`**: Holds the input image, the observed work, and the output URI.
- **`DemoExecuteTaskAct`**: Shows the options, progress, and result.

### 4.2 Android APIs Used
- `androidx.work.WorkManager`, `WorkContinuation`, `OneTimeWorkRequest`, `Worker`
- `androidx.work.Data` and `WorkInfo`
- `android.renderscript.ScriptIntrinsicBlur`
- `android.provider.MediaStore.Images`

### 4.3 Permissions & Configuration
- `android.permission.POST_NOTIFICATIONS` (API 33+) for the status notifications, requested by `MainActivity`.
- `DemoExecuteTaskAct` declares `DemoWorkManagerMainAct` as its parent activity.

### 4.4 Lifecycle Management
- The work continues when the screen is closed, and WorkManager keeps it across process restarts.
- The screen shows the state of the last chain when it opens again.

### 4.5 Error Handling
- A worker returns `Result.failure()` for a missing input or file, and the rest of the chain does not run.
- The screen shows no error message after a failure.

---

## 5. Verification

### 5.1 Test Scenarios
- Run each blur level until it finishes, and view the result.
- Cancel a running chain.
- Close and reopen the screen while the work is running.
- The module has no automated tests yet.

### 5.2 Expected Results
- The blurred image appears in the gallery. A higher level gives a stronger blur.
- After cancelling, the execute button returns.
- The running state is shown again after reopening.

### 5.3 Known Limitations
- This demo and DEMO-SYS-010 use the same unique work name and tag, so starting one replaces the other, and both show the same state.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Work States](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/states)
