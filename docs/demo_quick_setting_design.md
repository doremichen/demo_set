| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-012 |
| **Title** | Quick Setting Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Quick Setting Demo Design Document

This document outlines the architecture, design, and implementation details for the **Quick Setting Demo** module (`com.adam.app.demoset.quicksetting`) in DemoApp. It provides four Quick Settings tiles and one home screen widget. The app menu shows it as "System UI Integration Lab".

---

## 1. Overview

### 1.1 Purpose
Demonstrates how an app can offer actions outside its own screens, through Quick Settings tiles and an app widget.

### 1.2 Scope
- Toggle tile that changes its own label, icon, and state.
- Dialog tile that asks for confirmation over the notification shade.
- Shortcut tile that opens a screen.
- Secure tile that asks the user to unlock the device first.
- Requests to add a tile (API 33+) and to pin the widget (API 26+).
- Out of scope: changing real system settings. The tiles change only their own state.

### 1.3 Learning Objectives
- Learn the lifecycle and click handling of `TileService`.
- Handle tile clicks on a locked device with `isLocked()` and `unlockAndRun()`.
- Open a screen from a tile, including the `PendingIntent` required since API 34.
- Ask the system to add a tile or pin a widget.

### 1.4 References
- [Quick Settings Tiles Guide](https://developer.android.com/develop/ui/views/quicksettings-tiles)
- [App Widgets Overview](https://developer.android.com/develop/ui/views/appwidgets/overview)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: The toggle tile switches between active and inactive, vibrates, and posts a status notification.
- **FR-02**: The dialog tile shows a dialog and switches its state when the user confirms. On a locked device it shows only a toast.
- **FR-03**: The shortcut tile opens a result screen with its label and state. On a locked device it asks for unlock first.
- **FR-04**: The secure tile posts a notification as a sample sensitive action. On a locked device it asks for unlock first.
- **FR-05**: The main screen can request adding the toggle tile, and shows the result in a toast.
- **FR-06**: The main screen can request pinning the widget.
- **FR-07**: Tapping the widget opens the main screen.

### 2.2 Non-Functional Requirements
- **NFR-01**: Only the system can bind the tile services.
- **NFR-02**: Use immutable `PendingIntent` objects.
- **NFR-03**: Show a toast when a request is not supported by the Android version.

### 2.3 Use Cases
- **UC-01**: Toggle (`QuickSettingService`)
- **UC-02**: Configure by Dialog (`QuickSettingDialogService`)
- **UC-03**: Open Shortcut (`QuickSettingIntentService`)
- **UC-04**: Run Secure Action (`QuickSettingSecureService`)
- **UC-05**: Add Tile or Pin Widget (`QuickSettingActivity`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `QuickSettingActivity` with `QuickSettingViewModel`, and `QuickSettingResultAct`. The ViewModel only turns button clicks into navigation events.
- **Service**: Four `TileService` classes and `DemoAppWidgetProvider`. The system starts them, and they work without the main screen.
- The module has no Domain or Data layer and does not use Hilt.
- `QuickSettingService` selects the next tile state from a map, and each state is a subclass of `UpdateTemplate` (Strategy and Template Method patterns).

### 3.2 Architecture
```mermaid
graph TD
    UI["QuickSettingActivity"] --> VM["QuickSettingViewModel"]
    UI -->|request add tile| SBM["StatusBarManager"]
    UI -->|request pin widget| AWM["AppWidgetManager"]
    QS["Quick Settings panel"] --> T1["QuickSettingService"]
    QS --> T2["QuickSettingDialogService"]
    QS --> T3["QuickSettingIntentService"]
    QS --> T4["QuickSettingSecureService"]
    T3 --> Result["QuickSettingResultAct"]
    Home["Home screen"] --> W["DemoAppWidgetProvider"]
    W -->|tap| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class QuickSettingActivity {
        -QuickSettingViewModel viewModel
        -ActivityDemoQuickSettingBinding binding
        -requestAddTile()
        -requestPinWidget()
    }
    class QuickSettingViewModel {
        -MutableLiveData navigationEvent
        +getNavigationEvent() LiveData
        +onRequestAddTile()
        +onRequestPinWidget()
        +onExit()
        +onNavigationHandled()
    }
    class NavigationEvent {
        <<enumeration>>
        REQUEST_ADD_TILE
        REQUEST_PIN_WIDGET
        EXIT
    }
    class QuickSettingResultAct {
        +KEY_RESULT_SETTING_TITLE$ String
        +KEY_RESULT_SETTING_STATE$ String
    }
    class TileService {
        <<Android>>
    }
    class QuickSettingService {
        +onClick()
        -performVibration()
        -updateTileState()
    }
    class UpdateTemplate {
        <<abstract>>
        ~process(Context context, Tile tile)
        ~onMsg()* String
        ~onResId()* int
        ~onState()* int
    }
    class Active
    class InActive
    class UpdateContext {
        -Map strategyMap
        ~getInstance()$ UpdateContext
        ~update(Tile tile, Context context)
    }
    class QuickSettingDialogService {
        +onClick()
        -updateTileState()
        -createAlertDialog(String msg, OnClickListener positiveListener) Dialog
    }
    class QuickSettingIntentService {
        +onClick()
        -launchResultActivity()
    }
    class QuickSettingSecureService {
        +onStartListening()
        +onClick()
        -performSensitiveAction()
    }
    class DemoAppWidgetProvider {
        +onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds)
        ~updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId)$
    }

    QuickSettingActivity --> QuickSettingViewModel : observes
    QuickSettingViewModel --> NavigationEvent : sends
    QuickSettingActivity --> QuickSettingService : requests to add
    QuickSettingActivity --> DemoAppWidgetProvider : requests to pin
    TileService <|-- QuickSettingService : extends
    TileService <|-- QuickSettingDialogService : extends
    TileService <|-- QuickSettingIntentService : extends
    TileService <|-- QuickSettingSecureService : extends
    QuickSettingService --> UpdateContext : uses
    UpdateContext --> UpdateTemplate : selects
    UpdateTemplate <|-- Active : extends
    UpdateTemplate <|-- InActive : extends
    QuickSettingIntentService --> QuickSettingResultAct : opens
    DemoAppWidgetProvider --> QuickSettingActivity : opens
```

### 3.4 Interaction Design
1. **Add Tile**: The user taps the add button, or adds a tile by editing the Quick Settings panel. The button adds only the toggle tile.
2. **Click Tile**: The system binds the matching service and calls `onClick()`.
3. **Update Tile**: The service changes the `Tile` object and calls `updateTile()`.
4. **Open Screen**: The shortcut tile calls `startActivityAndCollapse()`, with a `PendingIntent` on API 34+ and an `Intent` on older versions.
5. **Pin Widget**: The user confirms the system dialog, and the widget appears on the home screen.

### 3.5 State Design

| Tile | State change | Locked device |
| :--- | :--- | :--- |
| Toggle | Switches on each click | Works |
| Dialog | Switches after confirmation | Shows a toast only |
| Shortcut | None | Asks for unlock, then opens the screen |
| Secure | Always active | Asks for unlock, then runs the action |

### 3.6 Data Design
- The tile state is kept by the system in the `Tile` object. The app stores nothing.
- The result screen receives the label and state as `Intent` extras.

---

## 4. Implementation

### 4.1 Key Components
- **`QuickSettingService`**: Toggle tile.
- **`QuickSettingDialogService`**: Dialog tile.
- **`QuickSettingIntentService`**: Shortcut tile.
- **`QuickSettingSecureService`**: Secure tile.
- **`DemoAppWidgetProvider`**: Widget with a click action.
- **`QuickSettingActivity`**: Explains the features and sends the add and pin requests.
- **`QuickSettingResultAct`**: Shows the data from the shortcut tile.

### 4.2 Android APIs Used
- `android.service.quicksettings.TileService` and `Tile`
- `android.app.StatusBarManager.requestAddTileService()` (API 33+)
- `android.appwidget.AppWidgetProvider` and `AppWidgetManager.requestPinAppWidget()` (API 26+)
- `android.widget.RemoteViews`
- `android.os.Vibrator`

### 4.3 Permissions & Configuration
- `android.permission.BIND_QUICK_SETTINGS_TILE` protects the four tile services.
- `android.permission.VIBRATE` for the toggle tile.
- `android.permission.POST_NOTIFICATIONS` (API 33+) for the status notifications, requested by `MainActivity`.
- The widget is configured in `res/xml/demo_widget_info.xml`.

### 4.4 Lifecycle Management
- The system creates and destroys the tile services as needed.
- The ViewModel clears each navigation event after it is handled, so it does not run again after a configuration change.

### 4.5 Error Handling
- The services do nothing if `getQsTile()` returns null.
- The add request reports success, already added, or failure with the result code.

---

## 5. Verification

### 5.1 Test Scenarios
- Add all four tiles, and tap each on an unlocked and on a locked device.
- Tap the add button on API 33+ and on an older version.
- Pin the widget, and tap it.
- The module has no automated tests yet.

### 5.2 Expected Results
- Each tile behaves as listed in the state table.
- The add button adds the toggle tile, or shows that the version is not supported.
- The widget opens the main screen.

### 5.3 Known Limitations
- The tile services are written for API 26+.
- The shortcut tile never changes its state, so the result screen always shows the same state.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [TileService Reference](https://developer.android.com/reference/android/service/quicksettings/TileService)
- [StatusBarManager Reference](https://developer.android.com/reference/android/app/StatusBarManager)
