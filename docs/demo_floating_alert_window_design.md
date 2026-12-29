| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-003 |
| **Title** | Floating Alert Window Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Floating Alert Window Demo Design Document

This document outlines the architecture, design, and implementation details for the **Floating Alert Window Demo** module (`com.adam.app.demoset.floatingwindow`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to add a custom view above other apps with `WindowManager`, and how to move it by dragging.

### 1.2 Scope
- Check the overlay permission, and open the system settings page to grant it.
- Open and close a floating window that is owned by a Service.
- Drag the window, with visual feedback inside the view.
- Out of scope: snapping to the screen edge, saving the position, and a foreground Service.

### 1.3 Learning Objectives
- Add, update, and remove a view with `WindowManager`.
- Calculate the window position from raw touch coordinates.
- Draw a custom view with `Canvas`.
- Share one touch event between a touch listener and `onTouchEvent()`.

### 1.4 References
- [WindowManager](https://developer.android.com/reference/android/view/WindowManager)
- [Custom Drawing](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Explain the overlay permission when the screen opens without it, and offer the settings page.
- **FR-02**: Show a round floating view in the center of the screen when the open button is tapped.
- **FR-03**: Move the window with the finger.
- **FR-04**: Move the red inner circle to the touch position, and return it to the center when the finger is lifted.
- **FR-05**: Remove the window when the close button is tapped.
- **FR-06**: Keep the window visible after the screen is closed.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not take the input focus or block touches outside the window.
- **NFR-02**: Remove the view when the Service is destroyed, so no window is leaked.

### 2.3 Use Cases
- **UC-01**: Grant Overlay Permission (`OverlayPermissionManager`)
- **UC-02**: Open and Close Floating Window (`FloatingWindowSvr`)
- **UC-03**: Drag Floating Window (`FloatingWindowSvr`, `CircleView`)

---

## 3. Design

### 3.1 Design Overview
- `DemoFloatingWindowAct` handles the buttons and the permission result.
- `FloatingWindowSvr` owns the window: it adds, moves, and removes it.
- `CircleView` draws the two circles and handles only its own look.
- `OverlayPermissionManager` (package `utils`) is shared with the Floating Alert Dialog demo.
- The demo has no ViewModel, because it has no UI state to keep.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoFloatingWindowAct"] --> Perm["OverlayPermissionManager"]
    Perm -->|startActivityForResult| Settings["Overlay settings page"]
    UI -->|startService, stopService| Svc["FloatingWindowSvr"]
    Svc -->|add, update, remove| WM["WindowManager"]
    WM --> Layout["float_layout.xml"]
    Layout --> Circle["CircleView"]
    Circle -->|touch events| Svc
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoFloatingWindowAct {
        -int REQUEST_ALTER_WINDOW$
        -OverlayPermissionManager mOverlayPermissionManager
        +openFloatingWindow(View view)
        +closeFloatingWindow(View view)
        +exit(View view)
        #onActivityResult(int requestCode, int resultCode, Intent data)
    }
    class OverlayPermissionManager {
        +hasOverlayPermission() boolean
        +checkAndRequestPermission()
    }
    class FloatingWindowSvr {
        -WindowManager mWM
        -LayoutParams mLayoutParams
        -FrameLayout mLayout
        -float mInitialTouchX
        -float mInitialTouchY
        -int mInitialWindowX
        -int mInitialWindowY
        -buildFloatingView()
        -handleTouch(View v, MotionEvent event) boolean
    }
    class CircleView {
        -float mCircle1X
        -float mCircle1Y
        -float mCircle2X
        -float mCircle2Y
        -float mRadius
        -Paint mPaint
        +onTouchEvent(MotionEvent event) boolean
        #onDraw(Canvas canvas)
    }
    DemoFloatingWindowAct --> OverlayPermissionManager : checks permission
    DemoFloatingWindowAct ..> FloatingWindowSvr : starts and stops
    FloatingWindowSvr --> CircleView : listens to touches
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoFloatingWindowAct
    participant Svc as FloatingWindowSvr
    participant WM as WindowManager
    participant View as CircleView
    User->>UI: tap open
    UI->>Svc: startService()
    Svc->>WM: addView()
    User->>View: touch down
    View->>Svc: handleTouch(): save the start values
    User->>View: move
    View->>Svc: handleTouch(): new x and y
    Svc->>WM: updateViewLayout()
    View->>View: onTouchEvent(): move the red circle
    User->>UI: tap close
    UI->>Svc: stopService()
    Svc->>WM: removeView() in onDestroy()
```

### 3.5 State Management
- The window is visible as long as the Service is running.
- `mLayoutParams` holds the current position. The start values of a drag are saved on `ACTION_DOWN`.
- `handleTouch()` always returns `false`, so `CircleView` also receives the event in `onTouchEvent()`.

### 3.6 Data Design
- No data is saved. The window always opens in the center.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoFloatingWindowAct`**: Handles the permission, and starts or stops the Service.
- **`FloatingWindowSvr`**: Inflates `float_layout.xml` and controls the window.
- **`CircleView`**: Draws a green background circle and a red inner circle. The view size is 60dp.
- **`OverlayPermissionManager`**: Shared helper for the overlay permission.

### 4.2 Android APIs Used
- `WindowManager` with `addView()`, `updateViewLayout()`, and `removeView()`
- `WindowManager.LayoutParams` with `TYPE_APPLICATION_OVERLAY` (API 26+), `FLAG_NOT_FOCUSABLE`, and `FLAG_NOT_TOUCH_MODAL`
- `MotionEvent.getRawX()` and `getRawY()`
- `Canvas` and `Paint`

### 4.3 Permissions & Configuration
- `SYSTEM_ALERT_WINDOW` is declared in the manifest. The user grants it on a settings page.
- From Android 11, the settings page shows the list of all apps, because the system ignores the package name in the Intent.
- `FloatingWindowSvr` and `DemoFloatingWindowAct` are declared with `exported="true"`.

### 4.4 Lifecycle Handling
- The window is added once, in `onCreate()` of the Service. Tapping open again does not add a second window.
- The Activity does not stop the Service when it closes, so the window stays above other apps. To remove it, the user must open the screen again and tap close.
- `onStartCommand()` returns `START_STICKY`, so the system can create the Service and the window again after the process is killed.

### 4.5 Error Handling
- `buildFloatingView()` shows a toast and stops if the `WindowManager` or the layout is null.
- `onActivityResult()` checks the permission again and shows a toast with the result.
- The open button does not check the permission. Without it, `addView()` throws an exception.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on API 26 or later:
1. Open the screen without the overlay permission.
2. Grant the permission, return, and tap open twice.
3. Drag the circle.
4. Close the screen and go to the home screen.
5. Open the screen again and tap close.

### 5.2 Expected Results
1. The explanation dialog is shown, and its button opens the settings page.
2. One round view is shown in the center.
3. The window follows the finger. The red circle returns to the center after the finger is lifted.
4. The window stays visible and can still be moved.
5. The window disappears.

### 5.3 Known Limitations
- `TYPE_APPLICATION_OVERLAY` does not exist before API 26, but the app supports API 24.
- The text on the screen says "long-pressing and moving", but the window moves at once, without a long press.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Request Special Permissions](https://developer.android.com/training/permissions/requesting-special)
- [Services Overview](https://developer.android.com/develop/background-work/services)
- Related demo: [demo_floating_alert_dialog_design.md](demo_floating_alert_dialog_design.md)
