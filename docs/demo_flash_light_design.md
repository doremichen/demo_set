| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-003 |
| **Title** | Flash Light Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Flash Light Demo Design Document

This document outlines the architecture, design, and implementation details for the **Flash Light Demo** module (`com.adam.app.demoset.flashlight`) in DemoApp. It controls the torch in two ways: an older one with `JobIntentService`, and a modern one with WorkManager.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to turn the camera torch on and off, and compares two ways to run the command in the background.

### 1.2 Scope
- A welcome screen to select the legacy or modern version.
- Turn the torch on and off with a switch.
- Show the state of the work in the modern version.
- Out of scope: opening the camera, and torch brightness.

### 1.3 Learning Objectives
- Control the torch with `CameraManager.setTorchMode()`.
- Compare `JobIntentService` with a WorkManager `Worker`.
- Hide both versions behind one use case interface.

### 1.4 References
- [CameraManager Reference](https://developer.android.com/reference/android/hardware/camera2/CameraManager)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Let the user select the legacy or modern version.
- **FR-02**: Ask for the camera permission, and close the screen if it is denied.
- **FR-03**: Turn the torch on or off with the switch.
- **FR-04**: Show the state of the work in the modern version.
- **FR-05**: Show the last switch position when a screen is opened again.

### 2.2 Non-Functional Requirements
- **NFR-01**: Run the torch command outside the main thread.
- **NFR-02**: Both versions use the same layout and use case interface.

### 2.3 Use Cases
- **UC-01**: Toggle Torch, Legacy (`LegacyToggleUseCase`)
- **UC-02**: Toggle Torch, Modern (`ModernToggleUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `FlashLightWelcomeAct` opens `FlashLightLegacyAct` or `FlashLightModernAct`. Each has its own ViewModel.
- **Domain**: `FlashLightUseCase` with two implementations, and the two background components `FlashLightService` and `FlashLightWork`.
- **Data**: `FlashLightMetadata` holds the keys and commands.
- The ViewModels create their use cases directly. The module does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    Welcome["FlashLightWelcomeAct"] --> LAct["FlashLightLegacyAct"]
    Welcome --> MAct["FlashLightModernAct"]
    LAct --> LVM["LegacyViewModel"]
    MAct --> MVM["ModernViewModel"]
    LVM --> LUC["LegacyToggleUseCase"]
    MVM --> MUC["ModernToggleUseCase"]
    LUC --> Svc["FlashLightService (JobIntentService)"]
    MUC --> Work["FlashLightWork (Worker)"]
    Svc --> CM["CameraManager"]
    Work --> CM
    Work -->|work state| MVM
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class FlashLightWelcomeAct {
        -gotoNext(Class clazz)
    }
    class FlashLightLegacyAct {
        -LegacyViewModel mViewModel
    }
    class FlashLightModernAct {
        -ModernViewModel mViewModel
    }
    class LegacyViewModel {
        -FlashLightUseCase mUseCase
        +toggleFlashlight(boolean enabled)
    }
    class ModernViewModel {
        -FlashLightUseCase mUseCase
        -LiveData mWorkInfos
        +toggleFlashlight(boolean enabled)
        +getWorkInfos() LiveData
    }
    class FlashLightUseCase {
        <<interface>>
        +execute(Context context, boolean enabled)
    }
    class LegacyToggleUseCase
    class ModernToggleUseCase
    class FlashLightService {
        +execute(Context context, String cmd)$
        #onHandleWork(Intent intent)
    }
    class FlashLightWork {
        -CameraManager mCameraManger
        +doWork() Result
    }

    FlashLightWelcomeAct --> FlashLightLegacyAct : opens
    FlashLightWelcomeAct --> FlashLightModernAct : opens
    FlashLightLegacyAct --> LegacyViewModel : uses
    FlashLightModernAct --> ModernViewModel : observes
    LegacyViewModel --> FlashLightUseCase : runs
    ModernViewModel --> FlashLightUseCase : runs
    FlashLightUseCase <|.. LegacyToggleUseCase : implements
    FlashLightUseCase <|.. ModernToggleUseCase : implements
    LegacyToggleUseCase --> FlashLightService : starts
    ModernToggleUseCase --> FlashLightWork : enqueues
```

### 3.4 Interaction Design
1. The user selects a version, and the screen asks for the camera permission.
2. The switch calls `toggleFlashlight()` in the ViewModel, which runs its use case.
3. **Legacy**: The use case sends a text command to `FlashLightService`, which selects the matching action.
4. **Modern**: The use case enqueues a `FlashLightWork` with the on or off value. The screen shows its state.
5. Both set the torch of the first camera.

### 3.5 State Design
- The switch position is kept in a system property of the process, so both versions share it. It is lost when the process ends, and the torch then also turns off.
- The modern version shows the state from `WorkInfo`. The legacy version always shows "pending".

### 3.6 Data Design
- No data is stored by the app. WorkManager keeps its own records of the work.

---

## 4. Implementation

### 4.1 Key Components
- **`FlashLightService`**: Runs the command as a `JobIntentService`.
- **`FlashLightWork`**: Runs the command as a WorkManager `Worker`.
- **`LegacyToggleUseCase`** and **`ModernToggleUseCase`**: Start the matching background component.

### 4.2 Android APIs Used
- `android.hardware.camera2.CameraManager.setTorchMode()`
- `androidx.core.app.JobIntentService` (deprecated)
- `androidx.work.WorkManager` and `Worker`

### 4.3 Permissions & Configuration
- `android.permission.CAMERA`, requested at runtime
- `FlashLightService` is protected by `android.permission.BIND_JOB_SERVICE`.

### 4.4 Lifecycle Management
- The torch stays on when the user leaves the screen. It turns off when the process ends or another app uses the camera.

### 4.5 Error Handling
- A `CameraAccessException` is written to the log. In the modern version, the work also fails.
- Without a flash unit, the switch does nothing.

---

## 5. Verification

### 5.1 Test Scenarios
- Turn the torch on and off in both versions.
- Turn it on in one version, then open the other.
- Deny the camera permission.
- The module has no automated tests yet.

### 5.2 Expected Results
- The torch follows the switch in both versions.
- The other version shows the switch as on.
- The modern version shows the state of the work.

### 5.3 Known Limitations
- The switch does not notice when the system or another app turns the torch off.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [JobIntentService Reference](https://developer.android.com/reference/androidx/core/app/JobIntentService)
- [WorkManager Guide](https://developer.android.com/develop/background-work/background-tasks/persistent)
