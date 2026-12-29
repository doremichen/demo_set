| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-001 |
| **Title** | Device Admin Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Device Admin Demo Design Document

This document outlines the architecture, design, and implementation details for the **Device Admin Demo** module (`com.adam.app.demoset.lockscreen`) in DemoApp. It locks the screen as a device administrator, and asks the user to confirm the device PIN, pattern, or password.

---

## 1. Overview

### 1.1 Purpose
Demonstrates two security features of the system: the Device Administration API for locking the screen, and `KeyguardManager` for verifying the user.

### 1.2 Scope
- Enable and disable the app as a device administrator.
- Lock the screen immediately.
- Verify the user with the device credential.
- Show each action in an on-screen log.
- Out of scope: remote locking, password rules, wiping data, and `BiometricPrompt` (see [demo_biometric_design.md](demo_biometric_design.md)).

### 1.3 Learning Objectives
- Declare a `DeviceAdminReceiver` and its policies.
- Ask the user to activate a device administrator, and remove it again.
- Check that the administrator is active before calling a protected API.
- Compare device administration with device credential confirmation, which needs no administrator.

### 1.4 References
- [Device Administration Overview](https://developer.android.com/guide/topics/admin/device-admin)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Ask the user to activate the device administrator, and show whether the user accepted.
- **FR-02**: Remove the device administrator.
- **FR-03**: Lock the screen when the administrator is active. Otherwise, write an error to the log.
- **FR-04**: Ask for the device credential, and show whether the verification succeeded.
- **FR-05**: Show the selected actions and their messages in the log.

### 2.2 Non-Functional Requirements
- **NFR-01**: Request only the `force-lock` policy.
- **NFR-02**: Only the system can send events to the admin receiver.
- **NFR-03**: Keep the log after a configuration change.

### 2.3 Use Cases
- **UC-01**: Enable Admin (`ENABLE_ADMIN`)
- **UC-02**: Disable Admin (`DISABLE_ADMIN`)
- **UC-03**: Force Lock Screen (`LOCK_SCREEN`)
- **UC-04**: Verify Device Credential (`SECURITY_LOCK`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoDeviceAdminAct` and `DeviceAdminViewModel`.
- **System entry**: `MyAdminReceiver`, called by the system when the administrator is enabled or disabled.
- Each menu item is a constant of the `AdminAction` enum, which holds its label and sends its own event (Strategy pattern).
- The Activity calls the system services, because these actions open system screens. The module has no Domain or Data layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoDeviceAdminAct"] -->|selected action| VM["DeviceAdminViewModel"]
    VM -->|navigation event, logs| UI
    UI -->|enable, disable, lock| DPM["DevicePolicyManager"]
    UI -->|verify user| KM["KeyguardManager"]
    DPM -->|enabled, disabled| Receiver["MyAdminReceiver"]
    Receiver --> Policy["res/xml/policies.xml"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoDeviceAdminAct {
        -ActivityResultLauncher mEnableAdminLauncher
        -ActivityResultLauncher mSecureLockLauncher
        -DeviceAdminViewModel mViewModel
        -DevicePolicyManager mDevPolicyManager
        -ComponentName mCompName
        -KeyguardManager mKeyguardManager
        -navigate(String s)
        -enableDeviceAdmin()
        -disableAdmin()
        -lockScreen()
        -showAuthentication()
    }
    class DeviceAdminViewModel {
        -MutableLiveData mLogs
        -MutableLiveData mAdminActions
        -MutableLiveData mNavigation
        +getLogs() LiveData
        +getAdminActions() LiveData
        +getNavigation() LiveData
        +addLog(String log)
        +doneNavigation()
        +buildAdminActions()
    }
    class AdminAction {
        <<enumeration>>
        ENABLE_ADMIN
        DISABLE_ADMIN
        LOCK_SCREEN
        SECURITY_LOCK
        EXIT
        +getResIdName()* int
        +process(DeviceAdminViewModel vm)*
    }
    class MyAdminReceiver {
        +onEnabled(Context context, Intent intent)
        +onDisabled(Context context, Intent intent)
    }
    class DeviceAdminReceiver {
        <<Android>>
    }

    DemoDeviceAdminAct --> DeviceAdminViewModel : observes
    DemoDeviceAdminAct --> AdminAction : runs the selected action
    DeviceAdminViewModel --> AdminAction : provides
    AdminAction --> DeviceAdminViewModel : sends event
    DemoDeviceAdminAct --> MyAdminReceiver : registers as admin
    DeviceAdminReceiver <|-- MyAdminReceiver : extends
```

### 3.4 Interaction Design
1. **Select**: The user taps a menu item. The matching `AdminAction` sends its name as a navigation event, and the Activity runs the action and then clears the event.
2. **Enable**: The Activity opens the system activation screen, and shows the result in a toast.
3. **Disable**: The Activity calls `removeActiveAdmin()`.
4. **Lock**: The Activity calls `lockNow()`, and the screen turns off.
5. **Verify**: The Activity opens the system credential screen, and shows the result in a toast.

### 3.5 State Design

| Action | Condition | When the condition is not met |
| :--- | :--- | :--- |
| Enable admin | Administrator is not active | Logs that it is already enabled |
| Disable admin | Administrator is active | Logs that there is nothing to disable |
| Force lock screen | Administrator is active | Logs an error |
| Security lock | A PIN, pattern, or password is set | Logs that no secure lock is configured |

### 3.6 Data Design
- The system stores whether the administrator is active. The app keeps only the log, in the ViewModel.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoDeviceAdminAct`**: Shows the menu and log, and calls the system services.
- **`DeviceAdminViewModel`**: Holds the menu actions, the navigation event, and the log.
- **`AdminAction`**: Defines the menu items.
- **`MyAdminReceiver`**: Makes the app a device administrator, and writes its changes to Logcat.

### 4.2 Android APIs Used
- `android.app.admin.DevicePolicyManager`: `isAdminActive()`, `removeActiveAdmin()`, and `lockNow()`
- `android.app.admin.DeviceAdminReceiver`
- `android.app.KeyguardManager`: `isKeyguardSecure()` and `createConfirmDeviceCredentialIntent()`
- `ActivityResultContracts.StartActivityForResult`

### 4.3 Permissions & Configuration
- `android.permission.BIND_DEVICE_ADMIN` protects the receiver, which must be exported to receive system events.
- The receiver handles `android.app.action.DEVICE_ADMIN_ENABLED`.
- `res/xml/policies.xml` declares the `force-lock` policy.

### 4.4 Lifecycle Management
- The result launchers are registered as Activity fields, so they can receive a result after the Activity is recreated.
- The administrator stays active after the app is closed, until the user or the app disables it.

### 4.5 Error Handling
- Each action checks its condition first and writes a message to the log instead of failing.
- An unknown action name is caught and logged.

---

## 5. Verification

### 5.1 Test Scenarios
- Enable the administrator, once accepting and once canceling.
- Lock the screen with and without an active administrator.
- Run the security lock with and without a PIN, and cancel it once.
- Disable the administrator.
- The module has no automated tests yet.

### 5.2 Expected Results
- The screen locks only when the administrator is active.
- The credential screen appears only when a secure lock is set.
- Each result is shown in a toast or in the log.

### 5.3 Known Limitations
- The app cannot be uninstalled while it is an active device administrator.
- `createConfirmDeviceCredentialIntent()` is deprecated since API 29. `BiometricPrompt` is its replacement.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [DevicePolicyManager Reference](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)
- [KeyguardManager Reference](https://developer.android.com/reference/android/app/KeyguardManager)
