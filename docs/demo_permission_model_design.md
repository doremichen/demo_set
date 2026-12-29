| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-015 |
| **Title** | Permission Model Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Permission Model Demo Design Document

This document outlines the architecture, design, and implementation details for the **Permission Model Demo** module (`com.adam.app.demoset.permissions`) in DemoApp. The app menu shows it as "Demo Modern Permission".

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to request runtime permissions with the Activity Result API, and how to react when the user denies them.

### 1.2 Scope
- Request one permission (camera), with a rationale and a link to the app settings.
- Request two permissions together (camera and microphone).
- Check the current permission status.
- Out of scope: using the camera or microphone, and special permissions such as overlay windows.

### 1.3 Learning Objectives
- Use `registerForActivityResult()` instead of `onRequestPermissionsResult()`.
- Decide when to show a rationale with `shouldShowRequestPermissionRationale()`.
- Guide the user to the app settings when the system no longer shows the dialog.

### 1.4 References
- [Request Runtime Permissions](https://developer.android.com/training/permissions/requesting)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Request the camera permission, and show the result. If it is already granted, show that without a request.
- **FR-02**: Show a rationale dialog before the request when the system recommends it.
- **FR-03**: When the camera permission is permanently denied, show a dialog that opens the app settings.
- **FR-04**: Request the camera and microphone permissions together, and show the result of each.
- **FR-05**: Show the current status of both permissions without a request.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the status text after a configuration change.
- **NFR-02**: Request a permission only after a user action.

### 2.3 Use Cases
- **UC-01**: Request Single Permission (`requestCameraPermission()`)
- **UC-02**: Request Multiple Permissions (`requestMultiplePermissions()`)
- **UC-03**: Check Permission Status (`checkPermissionStatus()`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `PermissionDemoActivity` and `PermissionViewModel`, connected by Data Binding.
- The ViewModel decides what to request. The Activity implements `PermissionRequester`, because launching a request and showing a dialog need an Activity.
- The module has no Domain or Data layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["PermissionDemoActivity"] -->|button clicks| VM["PermissionViewModel"]
    VM -->|PermissionRequester| UI
    UI --> Launcher["ActivityResultLauncher"]
    Launcher --> Dialog["System permission dialog"]
    Dialog -->|result| UI
    VM -->|check| CC["ContextCompat"]
    UI -->|permanently denied| Settings["App settings"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class PermissionDemoActivity {
        -PermissionViewModel mViewModel
        -ActivityResultLauncher mRequestSinglePermissionLauncher
        -ActivityResultLauncher mRequestMultiplePermissionsLauncher
        +onLaunchSinglePermission(String permission)
        +onLaunchMultiplePermissions(String[] permissions)
        +onHandleDenied(String permission)
        -showSettingsDialog()
    }
    class PermissionRequester {
        <<interface>>
        +onLaunchSinglePermission(String permission)
        +onLaunchMultiplePermissions(String[] permissions)
        +onHandleDenied(String permission)
    }
    class PermissionViewModel {
        -MutableLiveData mPermissionStatus
        -PermissionRequester mRequester
        +setRequester(PermissionRequester requester)
        +getPermissionStatus() LiveData
        +updateStatus(String status)
        +requestCameraPermission()
        +requestMultiplePermissions()
        +checkPermissionStatus()
        +handlePermissionResult(String permission, boolean isGranted)
    }

    PermissionRequester <|.. PermissionDemoActivity : implements
    PermissionDemoActivity --> PermissionViewModel : sends actions and results
    PermissionViewModel --> PermissionRequester : asks to launch
```

### 3.4 Interaction Design
1. **Single**: The ViewModel checks the camera permission. If it is not granted, the Activity shows the rationale when needed and launches the request.
2. **Single Result**: The Activity passes the result to the ViewModel. On denial, the ViewModel calls `onHandleDenied()`, which shows the denied text or the settings dialog.
3. **Multiple**: The Activity launches both permissions at once and shows one line for each result.
4. **Check**: The ViewModel reads both permissions and updates the status text.

### 3.5 State Design

| Camera permission | Rationale recommended | Behavior of the single request |
| :--- | :--- | :--- |
| Granted | - | Shows the granted text |
| Not granted, before the request | No | Launches the request |
| Not granted, before the request | Yes | Shows the rationale, then launches the request |
| Denied by the request | Yes | Shows the denied text |
| Denied by the request | No | Treated as permanently denied, shows the settings dialog |

### 3.6 Data Design
- The system stores the permission state. The app keeps only the status text in the ViewModel.

---

## 4. Implementation

### 4.1 Key Components
- **`PermissionDemoActivity`**: Registers the two launchers and shows the dialogs.
- **`PermissionViewModel`**: Checks permissions, starts requests, and holds the status text.
- **`PermissionRequester`**: Lets the ViewModel ask for a request without knowing the Activity class.

### 4.2 Android APIs Used
- `ActivityResultContracts.RequestPermission` and `RequestMultiplePermissions`
- `ContextCompat.checkSelfPermission()`
- `ActivityCompat.shouldShowRequestPermissionRationale()`
- `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`

### 4.3 Permissions & Configuration
- `android.permission.CAMERA`
- `android.permission.RECORD_AUDIO`

### 4.4 Lifecycle Management
- The launchers are registered as Activity fields, so they exist before the Activity starts and can receive a result after it is recreated.
- Each new Activity instance sets itself as the requester in `onCreate()`.

### 4.5 Error Handling
- A denied single permission is explained in the status text, or in the settings dialog.
- A denied multiple request only shows `DENIED` for that permission.

---

## 5. Verification

### 5.1 Test Scenarios
- Grant the camera permission, then request it again.
- Deny it once, request it again, and deny it a second time.
- Request both permissions, granting one and denying the other.
- Change a permission in the app settings, return, and check the status.
- The module has no automated tests yet.

### 5.2 Expected Results
- After the first denial, the next request shows the rationale first.
- After the second denial (API 30+), the settings dialog appears.
- The status text matches the system settings after a check.

### 5.3 Known Limitations
- The system does not report "permanently denied" directly. The app assumes it when no rationale is recommended after a denial.
- The status text is not refreshed when the user returns from the settings.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Activity Result API Guide](https://developer.android.com/training/basics/intents/result)
- [App Permissions Best Practices](https://developer.android.com/training/permissions/usage-notes)
