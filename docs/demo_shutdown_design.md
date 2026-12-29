| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-016 |
| **Title** | Shutdown Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Shutdown Demo Design Document

This document outlines the architecture, design, and implementation details for the **Shutdown Demo** module (`com.adam.app.demoset.shutdown`) in DemoApp. The screen itself uses the title "Power Management Demo".

---

## 1. Overview

### 1.1 Purpose
Demonstrates two ways to control device power, shell commands and a system intent, and shows why a normal app is not allowed to use them.

### 1.2 Scope
- Reboot, power off, reboot to recovery or bootloader, soft reboot, and turn off the screen with shell commands.
- Power off with the system shutdown intent.
- Detect root access.
- Out of scope: receiving shutdown broadcasts, and cleaning up app state before a shutdown.

### 1.3 Learning Objectives
- Run a shell command from an app, directly and through `su`.
- Understand which power actions need root or a system app.
- Handle a `SecurityException` from a protected intent.

### 1.4 References
- [Runtime Reference](https://developer.android.com/reference/java/lang/Runtime)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show whether the device has root access when the screen opens.
- **FR-02**: Run the shell command of the selected power action, and show the result.
- **FR-03**: On a rooted device, run the command again with `su` when it returns an error code.
- **FR-04**: Request a shutdown with the system intent, and show a message when it is denied.

### 2.2 Non-Functional Requirements
- **NFR-01**: Run the power commands outside the main thread.
- **NFR-02**: Do not crash on a device without root or system permissions.

### 2.3 Use Cases
- **UC-01**: Run Power Command (`ShutdownViewModel`)
- **UC-02**: Request Shutdown by Intent (`DemoShutdownActivity`)
- **UC-03**: Check Root Access (`ShutdownViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoShutdownActivity` and `ShutdownViewModel`, connected by Data Binding.
- The ViewModel runs the shell commands itself. The Activity sends the system intent, after an event from the ViewModel.
- The module has no Domain or Data layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoShutdownActivity"] -->|button clicks| VM["ShutdownViewModel"]
    VM -->|status, shutdown event| UI
    VM -->|background thread| Shell["Runtime.exec"]
    Shell -->|error code on a rooted device| SU["su -c"]
    UI -->|startActivity| Intent["REQUEST_SHUTDOWN intent"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoShutdownActivity {
        -ShutdownViewModel viewModel
        -ActivityDemoShutdownBinding binding
        -observeViewModel()
        -requestShutdown()
    }
    class ShutdownViewModel {
        -MutableLiveData statusMessage
        -MutableLiveData performIntentShutdown
        -Resources resources
        +getStatusMessage() LiveData
        +getPerformIntentShutdown() LiveData
        +onRebootClicked()
        +onShutdownClicked()
        +onRebootRecoveryClicked()
        +onRebootBootloaderClicked()
        +onSoftRebootClicked()
        +onScreenOffClicked()
        +onIntentShutdownClicked()
        +onIntentShutdownHandled()
        +onActionError(String error)
        -checkRootStatus()
        -executeCommand(String cmd)
        -isRooted() boolean
    }

    DemoShutdownActivity --> ShutdownViewModel : observes
```

### 3.4 Interaction Design
1. **Open**: The ViewModel checks for `su` and shows the root status.
2. **Shell Action**: The ViewModel shows an "attempting" text and runs the command in a new thread. If the command returns an error code and the device is rooted, it runs again with `su`. The status then shows the result.
3. **Intent Action**: The ViewModel sends an event. The Activity starts the shutdown intent, which asks the user to confirm, and then marks the event as handled.

| Button | Command |
| :--- | :--- |
| Standard Reboot | `reboot` |
| Power Off (Shell) | `reboot -p` |
| Power Off (System Intent) | `com.android.internal.intent.action.REQUEST_SHUTDOWN` |
| Reboot to Recovery | `reboot recovery` |
| Reboot to Bootloader | `reboot bootloader` |
| Soft Reboot (Zygote) | `setprop ctl.restart zygote` |
| Turn Off Screen (Power Key) | `input keyevent 26` |

### 3.5 State Design
- **Status text**: root status, then attempting, then success or failure.
- **Shutdown event**: set to true by the button, and reset to false after the Activity handles it.

### 3.6 Data Design
- The module stores no data.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoShutdownActivity`**: Shows the buttons and status, and sends the shutdown intent.
- **`ShutdownViewModel`**: Checks root access, runs the commands, and holds the status.

### 4.2 Android APIs Used
- `java.lang.Runtime.exec()` and `Process.waitFor()`
- `android.content.Intent` with an internal shutdown action
- `androidx.lifecycle.AndroidViewModel` and `LiveData`

### 4.3 Permissions & Configuration
- `android.permission.SHUTDOWN` is declared, but the system grants it only to system apps.
- The shell commands need root access.

### 4.4 Lifecycle Management
- The status is kept in the ViewModel after a configuration change.
- A running command is not stopped when the user leaves the screen.

### 4.5 Error Handling
- A failed command shows its exit code and whether the device is rooted.
- `IOException` and `InterruptedException` show the error message.
- `SecurityException` from the intent shows that the permission is required. Other exceptions show their message.

---

## 5. Verification

### 5.1 Test Scenarios
- Open the screen on a device without root, and tap each button.
- Tap each button on a rooted test device. The device will really reboot or power off, so save all work first.
- The module has no automated tests yet.

### 5.2 Expected Results
- Without root, the app shows an error for the protected actions and does not crash.
- With root, the selected action is performed.

### 5.3 Known Limitations
- The shutdown intent is an internal Android action, so it can differ between Android versions.
- Root detection only looks for `su` in the path, so it can miss some rooted devices.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Process Reference](https://developer.android.com/reference/java/lang/Process)
- [Manifest.permission.SHUTDOWN Reference](https://developer.android.com/reference/android/Manifest.permission#SHUTDOWN)
