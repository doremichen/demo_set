| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-002 |
| **Title** | Alarm Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Alarm Demo Design Document

This document outlines the architecture, design, and implementation details for the **Alarm Demo** module (`com.adam.app.demoset.alarm`) in DemoApp. It showcases robust usage of Android's `AlarmManager`, background broadcast handling with `WakeLock`, exact alarm permission management, and Clean Architecture combined with MVVM and Hilt.

---

## 1. Overview

### 1.1 Purpose
The Alarm Demo demonstrates how to correctly and robustly schedule system alarms using Android's `AlarmManager` across different scheduling strategies (exact, inexact, repeating, and idle-compatible). It also illustrates how to bridge background system callbacks (`BroadcastReceiver`) to modern reactive UI architectures (ViewModel, LiveData, DataBinding).

### 1.2 Scope
- Alarm strategies: `REPEAT`, `INEXACT_REPEAT`, `ALLOW_WHILE_IDLE`, and `EXACT_ALLOW_WHILE_IDLE`.
- Domain-driven validation rules for alarm intervals and offsets.
- Android 12+ (API 31+) Exact Alarm permission handling (`SCHEDULE_EXACT_ALARM`).
- Background processing safety using `PowerManager.WakeLock`.
- Full Clean Architecture separation: Domain, Data, and Presentation layers.

### 1.3 Learning Objectives
- Understand the trade-offs and API requirements of various `AlarmManager` scheduling methods.
- Learn how to implement Clean Architecture UseCases and Repositories for system service interactions.
- Handle background wake locks and local broadcast communication safely.
- Implement Android 12+ exact alarm permission request flows.

### 1.4 References
- [Android AlarmManager Documentation](https://developer.android.com/reference/android/app/AlarmManager)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Allow users to select an alarm strategy (`Repeat`, `Inexact Repeat`, `Allow While Idle`, `Exact Allow While Idle`).
- **FR-02**: Allow users to specify a trigger delay in seconds.
- **FR-03**: Validate input constraints (e.g., repeating alarms require $\ge 60$s, inexact repeating requires $\ge 15$ minutes).
- **FR-04**: Schedule alarms via `AlarmManager` using `ELAPSED_REALTIME_WAKEUP`.
- **FR-05**: Handle alarm triggers in a background `BroadcastReceiver` (`MyAlarmReceiver`), acquiring a temporary `WakeLock` to ensure task completion.
- **FR-06**: Notify the UI upon alarm firing, increment trigger count, and automatically reschedule if continuous looping is active.
- **FR-07**: Prompt user for exact alarm permission (`ACTION_REQUEST_SCHEDULE_EXACT_ALARM`) on Android 12+ devices when exact scheduling is requested.
- **FR-08**: Post a status notification each time the UI receives an alarm trigger.

### 2.2 Non-Functional Requirements
- **NFR-01**: Strict adherence to Clean Architecture and MVVM (Domain layer must have zero Android framework dependencies except context/utils where appropriate).
  - **Intentional exception**: `AlarmStrategy` encapsulates the radio button resource IDs, so each option, its strategy, and its rules stay in one place. This breaks `[RULE-ARCH-01]` but keeps the demo easy to read and maintain. Split the IDs into the Presentation layer if a second screen needs different IDs, or if the Domain layer becomes a pure Java module.
- **NFR-02**: Dependency Injection via Dagger Hilt (`@HiltViewModel`, `@Module`, `@Inject`).
- **NFR-03**: Reactive state management via `LiveData` and `DataBinding`.

### 2.3 Use Cases
- **UC-01**: Schedule Alarm (`ScheduleAlarmUseCase`) - validates interval and delegates to repository.
- **UC-02**: Cancel Alarm (`CancelAlarmUseCase`) - cancels pending alarm intents.
- **UC-03**: Handle Trigger (`MyAlarmReceiver`) - wakes CPU briefly and triggers local update broadcast.
- **UC-04**: Check Alarm Permission (`CheckAlarmPermissionUseCase`) - checks the exact alarm permission for strategies that need it.

---

## 3. Design

### 3.1 Design Overview
The module follows a layered Clean Architecture structure:
- **Domain Layer**: Contains pure business models (`AlarmStrategy`), repository interfaces (`AlarmRepository`), and atomic use cases (`ScheduleAlarmUseCase`, `CancelAlarmUseCase`, `CheckAlarmPermissionUseCase`).
- **Data Layer**: Implements repository contracts (`AlarmRepositoryImpl`) using Android `AlarmManager` and handles background alarm reception (`MyAlarmReceiver`).
- **Presentation Layer**: Implements `DemoAlarmAct` (Activity with DataBinding) and `AlarmViewModel` (Hilt View Model managing state and user actions).

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoAlarmAct"] --> VM["AlarmViewModel"]
    VM --> U1["ScheduleAlarmUseCase"]
    VM --> U2["CancelAlarmUseCase"]
    VM --> U3["CheckAlarmPermissionUseCase"]
    U1 --> Repo["AlarmRepository"]
    U2 --> Repo
    U3 --> Repo
    Repo --> Impl["AlarmRepositoryImpl"]
    Impl --> AM["AlarmManager"]
    AM --> Rec["MyAlarmReceiver"]
    Rec --> UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class AlarmStrategy {
        <<enumeration>>
        REPEAT
        INEXACT_REPEAT
        ALLOW_WHILE_IDLE
        EXACT_ALLOW_WHILE_IDLE
        +validate(long offset) String
        +requiresExactAlarm() boolean
        +getId() int
        +fromId(int id) AlarmStrategy
    }
    class AlarmRepository {
        <<interface>>
        +scheduleRepeating(long triggerTime, long interval)
        +scheduleInexactRepeating(long triggerTime, long interval)
        +scheduleAllowWhileIdle(long triggerTime)
        +scheduleExactAllowWhileIdle(long triggerTime)
        +cancel()
        +canScheduleExactAlarms() boolean
    }
    class AlarmRepositoryImpl {
        -Context mContext
        -AlarmManager mAlarmManager
        -PendingIntent mAlarmIntent
        +scheduleRepeating(...)
        +scheduleInexactRepeating(...)
        +scheduleAllowWhileIdle(...)
        +scheduleExactAllowWhileIdle(...)
        +cancel()
        +canScheduleExactAlarms() boolean
    }
    class ScheduleAlarmUseCase {
        -AlarmRepository mAlarmRepository
        +execute(long currentTime, long offsetMillis, AlarmStrategy strategy) String
    }
    class CancelAlarmUseCase {
        -AlarmRepository mAlarmRepository
        +execute()
    }
    class CheckAlarmPermissionUseCase {
        -AlarmRepository mAlarmRepository
        +execute(AlarmStrategy strategy) boolean
    }
    class AlarmViewModel {
        -ScheduleAlarmUseCase mScheduleAlarmUseCase
        -CancelAlarmUseCase mCancelAlarmUseCase
        -CheckAlarmPermissionUseCase mCheckAlarmPermissionUseCase
        -MutableLiveData mAlarmCount
        -MutableLiveData mIsRunning
        -SingleLiveEvent mExactAlarmPermissionEvent
        +toggleAlarmState()
        +requestSchedule()
        +incrementCount()
    }
    class DemoAlarmAct {
        -AlarmViewModel mViewModel
        -UIReceiver mUIReceiver
        #onCreate(Bundle savedInstanceState)
        -openExactAlarmSettings()
    }
    class MyAlarmReceiver {
        +onReceive(Context context, Intent intent)
    }

    AlarmRepository <|.. AlarmRepositoryImpl : implements
    AlarmRepository <-- ScheduleAlarmUseCase : uses
    AlarmRepository <-- CancelAlarmUseCase : uses
    AlarmRepository <-- CheckAlarmPermissionUseCase : uses
    ScheduleAlarmUseCase <-- AlarmViewModel : uses
    CancelAlarmUseCase <-- AlarmViewModel : uses
    CheckAlarmPermissionUseCase <-- AlarmViewModel : uses
    AlarmViewModel <-- DemoAlarmAct : observes
    MyAlarmReceiver --> DemoAlarmAct : broadcasts
    AlarmStrategy <-- ScheduleAlarmUseCase : validates
    AlarmStrategy <-- CheckAlarmPermissionUseCase : checks
```

### 3.4 Interaction Design
1. **User Action**: User enters delay, selects strategy, and taps start/stop button.
2. **ViewModel Processing**: `AlarmViewModel` parses the delay and calls `CheckAlarmPermissionUseCase`. If the permission is missing, it stops and sends a one-time event, and `DemoAlarmAct` opens the system settings. Otherwise it invokes `ScheduleAlarmUseCase`, which validates the offset.
3. **Repository Execution**: `AlarmRepositoryImpl` sets the alarm via `AlarmManager`.
4. **Trigger Event**: When time elapses, `AlarmManager` fires `MyAlarmReceiver`.
5. **WakeLock & Broadcast**: `MyAlarmReceiver` acquires a 5-second `WakeLock` and broadcasts an update intent.
6. **UI Update**: `DemoAlarmAct`'s inner `UIReceiver` receives the broadcast, increments the count in `AlarmViewModel`, requests the next schedule if still running, and posts a status notification.

### 3.5 State Design
- **Idle State**: Alarm is inactive; start button displays "Start".
- **Running State**: Alarm is active; start button displays "Stop"; periodic triggers increment counter.
- **Permission Check State**: Verifies `canScheduleExactAlarms()` on Android 12+ before scheduling exact alarms.

### 3.6 Data Design
- No local database persistence required; state is maintained transiently in `AlarmViewModel` and system `AlarmManager`.

---

## 4. Implementation

### 4.1 Key Components
- **`AlarmStrategy`**: Encapsulates strategy enums and validation logic (`[RULE-PAT-01]`).
- **`AlarmRepositoryImpl`**: Concrete wrapper around Android `AlarmManager`.
- **`MyAlarmReceiver`**: Broadcast receiver equipped with `PowerManager.WakeLock`.
- **`AlarmViewModel`**: Manages UI state (`LiveData`) and coordinates use cases.
- **`DemoAlarmAct`**: Activity hosting DataBinding and dynamic receiver registration.

### 4.2 Android APIs Used
- `android.app.AlarmManager` (`setRepeating`, `setInexactRepeating`, `setAndAllowWhileIdle`, `setExactAndAllowWhileIdle`)
- `android.app.PendingIntent`
- `android.content.BroadcastReceiver`
- `android.os.PowerManager.WakeLock`
- `android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`

### 4.3 Permissions & Configuration
- `android.permission.SCHEDULE_EXACT_ALARM` (Declared in Manifest / requested through system settings for API 31+)
- `android.permission.USE_EXACT_ALARM` (Declared in Manifest / granted at install time for API 33+)
- `android.permission.POST_NOTIFICATIONS` (Declared in Manifest / needed for the status notification on API 33+; not requested by this screen)
- `android.permission.WAKE_LOCK`

### 4.4 Lifecycle Management
- ViewModel survives configuration changes.
- Broadcast receiver `UIReceiver` registered dynamically in `onCreate()` and unregistered in `onDestroy()`. It uses `ContextCompat.registerReceiver()`, which also works on API levels below 26.
- `UIReceiver` and `MyAlarmReceiver` are not exported, so other apps cannot fake an alarm trigger.

### 4.5 Error Handling
- Invalid delay inputs or strategy violation return explicit error messages via `LiveData<String>`, which triggers toast notifications in `DemoAlarmAct`.

---

## 5. Verification

### 5.1 Test Scenarios
- **Unit Tests**:
  - `ScheduleAlarmUseCaseTest`: Verifies validation rules (e.g. < 60s for repeat fails, valid offset succeeds).
  - `CheckAlarmPermissionUseCaseTest`: Verifies that only the exact strategy needs the permission.
  - `AlarmViewModelTest`: Verifies state toggling, count incrementing, and that nothing is scheduled without permission.
  - `DemoAlarmActTest` (Robolectric): Verifies option selection, the permission flow, and trigger handling on API 24, 31, and 33.
- **UI Tests**:
  - `DemoAlarmActUITest`: Verifies view rendering, input fields, and strategy selection buttons.

### 5.2 Expected Results
- All unit tests and instrumented UI tests pass successfully.
- Alarms successfully trigger broadcast events and update UI counts.

### 5.3 Known Limitations
- Exact alarms on Android 12+ require user granting permission in system settings if not pre-granted. After granting it, the user must tap start again.
- Counting, rescheduling, and notifications depend on `UIReceiver`, so they only work while `DemoAlarmAct` is alive.

---

## 6. References
- [AlarmManager Guide](https://developer.android.com/training/scheduling/alarms)
- [Clean Architecture on Android](https://developer.android.com/topic/architecture)
