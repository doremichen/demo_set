| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-002 |
| **Title** | Floating Alert Dialog Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Floating Alert Dialog Demo Design Document

This document outlines the architecture, design, and implementation details for the **Floating Alert Dialog Demo** module (`com.adam.app.demoset.floatingDlg`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to show a dialog above other apps. A Service shows the dialog, so it stays visible after its Activity is closed.

### 1.2 Scope
- Check the overlay permission, and open the system settings page to grant it.
- Show a system-level `AlertDialog` from a started Service.
- Close the Activity 3 seconds later, while the dialog stays.
- Out of scope: dialogs with input fields, and moving the dialog.

### 1.3 Learning Objectives
- Use the special permission `SYSTEM_ALERT_WINDOW`.
- Set the window type of a dialog to `TYPE_APPLICATION_OVERLAY`.
- Create a dialog with the application context instead of an Activity.

### 1.4 References
- [TYPE_APPLICATION_OVERLAY](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#TYPE_APPLICATION_OVERLAY)
- [Request Special Permissions](https://developer.android.com/training/permissions/requesting-special)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Explain the overlay permission when the screen opens without it, and offer the settings page.
- **FR-02**: Show the floating dialog when the start button is tapped and the permission is granted.
- **FR-03**: Close the screen automatically 3 seconds after the dialog is requested.
- **FR-04**: Keep the dialog on top until the user taps OK.
- **FR-05**: Close the screen with the exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not start the Service without the overlay permission.
- **NFR-02**: Let touches outside the dialog reach the window behind it.

### 2.3 Use Cases
- **UC-01**: Grant Overlay Permission (`OverlayPermissionManager`)
- **UC-02**: Show Floating Dialog (`FloatingDialogSvr`)

---

## 3. Design

### 3.1 Design Overview
- `DemoFloatingDialogAct` handles the buttons and the permission result.
- `FloatingDialogSvr` creates and shows the dialog.
- `OverlayPermissionManager` (package `utils`) checks and requests the permission. The Floating Alert Window demo uses it too.
- The demo has no ViewModel, because it has no UI state to keep.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoFloatingDialogAct"] --> Perm["OverlayPermissionManager"]
    Perm -->|startActivityForResult| Settings["Overlay settings page"]
    UI -->|startService: ACTION_SHOW_FLOATING_DIALOG| Svc["FloatingDialogSvr"]
    Svc --> Dialog["AlertDialog"]
    Dialog -->|TYPE_APPLICATION_OVERLAY| WM["Window system"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoFloatingDialogAct {
        -int REQUEST_ALTER_WINDOW$
        -OverlayPermissionManager mOverlayPermissionManager
        +onStartFloatingDialog(View v)
        +onClose(View v)
        -triggerDialog()
        #onActivityResult(int requestCode, int resultCode, Intent data)
    }
    class OverlayPermissionManager {
        -Activity mActivity
        -int mRequestCode
        +hasOverlayPermission() boolean
        +checkAndRequestPermission()
        -showPermissionExplanationDialog()
        -openOverlaySettings()
    }
    class FloatingDialogSvr {
        +String ACTION_SHOW_FLOATING_DIALOG$
        -AlertDialog mDialog
        +onStartCommand(Intent intent, int flags, int startId) int
        -floatingDialog(Context context) AlertDialog
    }
    DemoFloatingDialogAct --> OverlayPermissionManager : checks permission
    DemoFloatingDialogAct ..> FloatingDialogSvr : starts and stops
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoFloatingDialogAct
    participant Perm as OverlayPermissionManager
    participant Svc as FloatingDialogSvr
    participant Dialog as AlertDialog
    UI->>Perm: checkAndRequestPermission()
    opt permission missing
        Perm->>User: explanation dialog, then settings page
    end
    User->>UI: tap start
    UI->>Perm: hasOverlayPermission()
    UI->>Svc: startService()
    Svc->>Dialog: create, set window type
    Svc->>Dialog: show()
    Note over UI: 3 seconds later
    UI->>UI: finish()
    UI->>Svc: stopService() in onDestroy()
    Note over Dialog: stays visible
    User->>Dialog: tap OK
```

### 3.5 State Management
- The permission state is read from the system each time. It is not cached.
- `FloatingDialogSvr` creates one dialog in `onCreate()`. Further start commands show the same dialog again.

### 3.6 Data Design
- The demo uses only one Intent action, `ACTION_SHOW_FLOATING_DIALOG`, defined in `DemoAppConstants`.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoFloatingDialogAct`**: Handles the permission, starts the Service, and closes itself with a delayed task.
- **`FloatingDialogSvr`**: A started Service that owns the dialog.
- **`OverlayPermissionManager`**: Shared helper for the overlay permission.

### 4.2 Android APIs Used
- `Settings.canDrawOverlays()` and `Settings.ACTION_MANAGE_OVERLAY_PERMISSION`
- `Service`, started with `startService()`
- `android.app.AlertDialog` with `TYPE_APPLICATION_OVERLAY` (API 26+) and `FLAG_NOT_TOUCH_MODAL`
- `Handler.postDelayed()`

### 4.3 Permissions & Configuration
- `SYSTEM_ALERT_WINDOW` is declared in the manifest. The user grants it on a settings page, not in a runtime dialog.
- From Android 11, the settings page shows the list of all apps, because the system ignores the package name in the Intent.
- `FloatingDialogSvr` and `DemoFloatingDialogAct` are declared with `exported="true"`.

### 4.4 Lifecycle Handling
- The Activity stops the Service in `onDestroy()`.
- The Service does not dismiss the dialog in `onDestroy()`. The dialog uses the application context, so it stays until the user taps OK. This is the main point of the demo.
- `onStartCommand()` returns `START_REDELIVER_INTENT`. If the system stops the process while the Service is running, the last Intent is delivered again.

### 4.5 Error Handling
- Without the permission, the start button does nothing.
- `onActivityResult()` checks the permission again and shows a toast with the result.
- `onBind()` throws `UnsupportedOperationException`, because binding is not supported.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on API 26 or later:
1. Open the screen without the overlay permission.
2. Grant the permission, return, and tap start.
3. Wait 3 seconds, then go to the home screen.
4. Tap OK.
5. Tap start without the permission.

### 5.2 Expected Results
1. The explanation dialog is shown, and its button opens the settings page.
2. The floating dialog is shown.
3. The Activity closes, and the dialog stays on top.
4. The dialog closes.
5. Nothing happens.

### 5.3 Known Limitations
- `TYPE_APPLICATION_OVERLAY` does not exist before API 26, but the app supports API 24.
- Only this Activity closes after 3 seconds. The main menu behind it stays open.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Services Overview](https://developer.android.com/develop/background-work/services)
- [Dialogs](https://developer.android.com/develop/ui/views/components/dialogs)
- Related demo: [demo_floating_alert_window_design.md](demo_floating_alert_window_design.md)
