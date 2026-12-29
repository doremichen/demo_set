| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-DYN-001 |
| **Title** | Dynamic Delivery Demo Design Document |
| **Category** | Dynamic Delivery |
| **Status** | Approved |

# Dynamic Delivery Demo Design Document

This document outlines the architecture, design, and implementation details for the **Dynamic Delivery Demo** module (`com.adam.app.demoset.dynamicdelivery`) in DemoApp. The module that is installed on demand is in `features/dynamic_feature`.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to download, install, open, and remove a feature module while the app is running, with Play Feature Delivery.

### 1.2 Scope
- Check if the module is installed.
- Install the module on demand and show the progress.
- Open the screen of the module.
- Request the removal of the module.
- Out of scope: modules that are installed with the app, instant apps, and the confirmation for large downloads.

### 1.3 Learning Objectives
- Configure an on-demand feature module.
- Use `SplitInstallManager` and listen to the install session.
- Use SplitCompat to open new code without a restart of the app.
- Use the State pattern with an enum for the install states.

### 1.4 References
- [Play Feature Delivery](https://developer.android.com/guide/playcore/feature-delivery)
- [On-Demand Delivery](https://developer.android.com/guide/playcore/feature-delivery/on-demand)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the status of the module and of the installation.
- **FR-02**: Install the module with a button, and show the download progress.
- **FR-03**: Open the module with a button. The button is active only if the module is installed.
- **FR-04**: Request the removal with a button. The button is active only if the module is installed.
- **FR-05**: Log all steps, and show a toast after an error or a removal request.

### 2.2 Non-Functional Requirements
- **NFR-01**: The app does not depend on the classes of the module. It opens the screen by name.
- **NFR-02**: The module can be used directly after the installation, without a restart.

### 2.3 Use Cases
- **UC-01**: Check Module Status (`DynamicDeliveryViewModel`)
- **UC-02**: Install Module (`DynamicDeliveryController`)
- **UC-03**: Open Module (`DynamicDeliveryActivity`)
- **UC-04**: Remove Module (`DynamicDeliveryController`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DynamicDeliveryActivity` and `DynamicDeliveryViewModel`, connected with Data Binding.
- **Controller**: `DynamicDeliveryController` wraps `SplitInstallManager`.
- **State pattern**: `InstallSessionState` has one constant for each install state, which updates the ViewModel. `InstallSessionStateContext` selects the constant.
- **Feature module**: `DynamicFeatureActivity` shows a welcome text.
- The demo has no domain layer, and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    subgraph App["Module app"]
        UI["DynamicDeliveryActivity"] --> VM["DynamicDeliveryViewModel"]
        VM --> Ctrl["DynamicDeliveryController"]
        VM --> Ctx["InstallSessionStateContext"]
        Ctx --> State["InstallSessionState"]
        State -->|update| VM
    end
    subgraph Feature["Module dynamic_feature"]
        DF["DynamicFeatureActivity"]
    end
    Ctrl --> SIM["SplitInstallManager"]
    SIM --> Play["Google Play"]
    SIM -->|session state| VM
    UI -->|Intent with class name| DF
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DynamicDeliveryActivity {
        -DynamicDeliveryViewModel mViewModel
        -setupObservers()
        -launchModule()
    }
    class DynamicDeliveryViewModel {
        -DynamicDeliveryController mController
        -InstallSessionStateContext mStateContext
        -int mSessionId
        +checkModuleStatus()
        +onInstallClicked()
        +onLaunchClicked()
        +onUninstallClicked()
        +updateStatus(String label)
        +updateProgress(int progress)
        +updateProgressVisible(boolean visible)
        +addLog(String message)
    }
    class DynamicDeliveryController {
        -SplitInstallManager mSplitInstallManager
        +isModuleInstalled() boolean
        +installModule(OnControllerCallback callback)
        +uninstallModule(OnControllerCallback callback)
        +registerListener(SplitInstallStateUpdatedListener listener)
        +unregisterListener(SplitInstallStateUpdatedListener listener)
    }
    class OnControllerCallback {
        <<interface>>
        +onSessionIdReceived(int sessionId)
        +onFailure(String errorMessage)
        +onStateUpdate(SplitInstallSessionState state)
        +onUninstallRequested()
    }
    class InstallSessionStateContext {
        -InstallSessionState mCurrentState
        +handle(DynamicDeliveryViewModel viewModel, SplitInstallSessionState sessionState)
    }
    class InstallSessionState {
        <<enumeration>>
        PENDING
        DOWNLOADING
        INSTALLING
        INSTALLED
        FAILED
        CANCELED
        UNKNOWN
        +from(int status)$ InstallSessionState
        +updateUi(DynamicDeliveryViewModel viewModel, SplitInstallSessionState sessionState)*
    }
    class DynamicFeatureActivity
    DynamicDeliveryActivity --> DynamicDeliveryViewModel : observes
    DynamicDeliveryActivity ..> DynamicFeatureActivity : opens by name
    DynamicDeliveryViewModel --> DynamicDeliveryController : uses
    DynamicDeliveryViewModel --> InstallSessionStateContext : delegates
    DynamicDeliveryViewModel ..|> OnControllerCallback
    InstallSessionStateContext --> InstallSessionState : selects
    InstallSessionState ..> DynamicDeliveryViewModel : updates
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DynamicDeliveryActivity
    participant VM as DynamicDeliveryViewModel
    participant Ctrl as DynamicDeliveryController
    participant Play as SplitInstallManager
    participant State as InstallSessionState
    User->>VM: onInstallClicked()
    VM->>Ctrl: installModule(callback)
    Ctrl->>Play: startInstall(request)
    Play-->>VM: onSessionIdReceived(id)
    loop each state change
        Play-->>VM: session state
        VM->>State: updateUi()
        State->>VM: status and progress
    end
    User->>VM: onLaunchClicked()
    VM-->>UI: launch event
    UI->>UI: open DynamicFeatureActivity by name
```

### 3.5 State Management
- The ViewModel has `LiveData` for the status, the progress, the three buttons, the log, the toast, and the launch event.
- `mSessionId` filters the updates, so only the session of this screen is shown.
- The launch event is reset after it is handled. The toast is not reset.

| Session state | Screen |
| :--- | :--- |
| `PENDING`, `INSTALLING` | status text and progress bar |
| `DOWNLOADING` | status text and progress in percent |
| `INSTALLED` | progress bar hidden, buttons updated |
| `FAILED`, `CANCELED` | progress bar hidden, the error code is shown for `FAILED` |
| any other state | only a log entry |

### 3.6 Data Design
- **Module name**: `dynamic_feature` (`MODULE_NAME_DYNAMIC`).
- **Module screen**: `com.adam.app.demoset.dynamicfeature.DynamicFeatureActivity`.
- The log is kept only in memory.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DynamicDeliveryActivity`**: Shows the state and opens the module.
- **`DynamicDeliveryViewModel`**: Receives the session updates, and keeps the state of the screen.
- **`DynamicDeliveryController`**: Starts the installation and the removal.
- **`InstallSessionState`**: Updates the ViewModel for each install state.
- **`DynamicFeatureActivity`**: Kotlin screen in the feature module.
- **`DemoApplication`**: Calls `SplitCompat.install()` for the whole app.

### 4.2 Android APIs Used
- Play Feature Delivery 2.1.0: `SplitInstallManager`, `SplitInstallRequest`, and `SplitInstallStateUpdatedListener`
- `SplitCompat.install()` and `SplitCompat.installActivity()`

### 4.3 Permissions & Configuration
- No permissions are needed.
- `app/build.gradle` lists the module in `dynamicFeatures`. The module depends on `:app`.
- The manifest of the module uses `dist:on-demand` and `dist:fusing` with `include="true"`.
- A real download needs an app from Google Play. For a local test, use `bundletool` with the option `--local-testing`.

### 4.4 Lifecycle Handling
- The ViewModel registers the listener in its constructor, and removes it in `onCleared()`.
- An installation continues if the screen is closed. The new ViewModel shows only the installed state, not the progress.
- `deferredUninstall()` removes the module later, when the app is in the background. The module stays usable until then.

### 4.5 Error Handling
- A failed request is shown in the log and as a toast. Error -5 (API not available) has its own text.
- A failed session shows its error code.
- If the module cannot be opened, a toast is shown.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks with an app from a Google Play test track, or with `bundletool --local-testing`:
1. Open the screen without the module.
2. Tap Install.
3. Tap Launch.
4. Tap Uninstall (only with Google Play).

### 5.2 Expected Results
1. Only the Install button is active. The status should be "Not Installed", but "Unknown (-1)" is shown now, see below.
2. The progress is shown, then the status "Installed". The other two buttons become active.
3. The welcome screen of the module opens.
4. A toast says that the removal is requested.

### 5.3 Known Limitations
- The status always starts with "Unknown (-1)", because the constructor of the ViewModel replaces the correct status.
- The states `DOWNLOADED`, `CANCELING`, and `REQUIRES_USER_CONFIRMATION` are not handled. A download that needs a confirmation does not continue.
- If the app is started from Android Studio, the module is usually installed together with the app.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Test Feature Modules Locally](https://developer.android.com/guide/playcore/feature-delivery/on-demand#local-testing)
- [SplitInstallManager](https://developer.android.com/reference/com/google/android/play/core/splitinstall/SplitInstallManager)
