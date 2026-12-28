| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-003 |
| **Title** | System Monitor Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# System Monitor Demo Design Document

This document outlines the architecture, design, and implementation details for the **System Monitor Demo** module (`:features:sysmonitor`, package `com.adam.app.demoset.sysmonitor`) in DemoApp. It showcases real-time battery, storage, and memory monitoring in a standalone Android library module.

---

## 1. Overview

### 1.1 Purpose
The System Monitor Demo shows the current battery level, storage usage, and memory status of the device. It also demonstrates static modularization: the feature lives in its own library module, separate from `:app`.

### 1.2 Scope
- Battery level via the sticky `ACTION_BATTERY_CHANGED` broadcast and `BatteryManager` extras.
- Storage usage of the data partition via `StatFs`.
- Memory status via `ActivityManager.MemoryInfo`.
- Periodic polling with a main thread `Handler`.
- MVVM presentation with Data Binding and Hilt.
- Out of scope: CPU usage. Apps cannot read `/proc/stat` since Android 8.0 (API 26).

### 1.3 Learning Objectives
- Learn how to read battery, storage, and memory metrics on Android.
- Implement periodic polling and expose the result as `LiveData`.
- Isolate a feature in a static library module with its own Hilt bindings.

### 1.4 References
- [ActivityManager.MemoryInfo Documentation](https://developer.android.com/reference/android/app/ActivityManager.MemoryInfo)
- [BatteryManager Documentation](https://developer.android.com/reference/android/os/BatteryManager)
- [StatFs Documentation](https://developer.android.com/reference/android/os/StatFs)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Display the battery level as a percentage and a progress bar.
- **FR-02**: Display used and total storage of the data partition in GB.
- **FR-03**: Display available and total RAM in MB.
- **FR-04**: Refresh all metrics every 2 seconds.
- **FR-05**: Display the time of the last update.

### 2.2 Non-Functional Requirements
- **NFR-01**: Lightweight polling to prevent excessive battery drain.
- **NFR-02**: The feature module must not depend on `:app`.
- **NFR-03**: Dependency Injection via Hilt.

### 2.3 Use Cases
- **UC-01**: Get System Status (`GetSystemStatusUseCase.execute()`) - starts polling and returns the status stream.
- **UC-02**: Stop Monitoring (`GetSystemStatusUseCase.cleanup()`) - stops polling.

---

## 3. Design

### 3.1 Design Overview
- **Domain Layer**: `SystemStatus` model, `ISystemMonitorRepository` interface, and `GetSystemStatusUseCase`. The status stream is exposed as `LiveData`.
- **Data Layer**: `SystemMonitorRepositoryImpl` polls the Android system APIs and formats the values.
- **Presentation Layer**: `SysMonitorActivity` and `SysMonitorViewModel`. The layout reads the ViewModel through Data Binding.
- **DI**: `MonitorModule` binds the repository implementation as a singleton.

### 3.2 Architecture
```mermaid
graph TD
    App[":app"] --> UI["SysMonitorActivity"]
    UI --> VM["SysMonitorViewModel"]
    VM --> UC["GetSystemStatusUseCase"]
    UC --> Repo["ISystemMonitorRepository"]
    Repo --> Impl["SystemMonitorRepositoryImpl"]
    Impl --> BM["BatteryManager extras"]
    Impl --> FS["StatFs"]
    Impl --> AM["ActivityManager"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class SysMonitorActivity {
        -SysMonitorViewModel viewModel
        -ActivitySysMonitorBinding binding
        #onCreate(Bundle savedInstanceState)
    }
    class SysMonitorViewModel {
        -GetSystemStatusUseCase getSystemStatusUseCase
        -LiveData systemStatus
        +getSystemStatus() LiveData
        #onCleared()
    }
    class GetSystemStatusUseCase {
        -ISystemMonitorRepository repository
        +execute() LiveData
        +cleanup()
    }
    class ISystemMonitorRepository {
        <<interface>>
        +getSystemStatus() LiveData
        +startMonitoring()
        +stopMonitoring()
    }
    class SystemMonitorRepositoryImpl {
        -Context context
        -MutableLiveData statusLiveData
        -Handler handler
        -boolean isMonitoring
        +getSystemStatus() LiveData
        +startMonitoring()
        +stopMonitoring()
    }
    class SystemStatus {
        -int batteryLevel
        -String storageUsage
        -String memoryUsage
        -long timestamp
    }
    class MonitorModule {
        +bindSystemMonitorRepository(SystemMonitorRepositoryImpl impl) ISystemMonitorRepository
    }
    class DateUtils {
        +formatTimestamp(long timestamp) String
    }

    SysMonitorActivity --> SysMonitorViewModel : binds to layout
    SysMonitorActivity --> DateUtils : formats time in layout
    SysMonitorViewModel --> GetSystemStatusUseCase : uses
    GetSystemStatusUseCase --> ISystemMonitorRepository : uses
    ISystemMonitorRepository <|.. SystemMonitorRepositoryImpl : implements
    SystemMonitorRepositoryImpl --> SystemStatus : creates
    MonitorModule --> SystemMonitorRepositoryImpl : binds
```

### 3.4 Interaction Design
1. **Open Screen**: `SysMonitorActivity` creates `SysMonitorViewModel`, whose constructor calls `GetSystemStatusUseCase.execute()`.
2. **Start Polling**: `SystemMonitorRepositoryImpl` posts a `Runnable` that runs immediately and then every 2 seconds.
3. **Update**: Each run reads the three metrics and sets a new `SystemStatus` on the `LiveData`.
4. **Render**: Data Binding updates the battery, storage, and memory cards and the last update time.
5. **Close Screen**: `SysMonitorViewModel.onCleared()` calls `cleanup()`, which stops polling.

### 3.5 State Design
- **Monitoring**: `isMonitoring` is true and the `Runnable` reschedules itself. Repeated start calls are ignored.
- **Stopped**: `isMonitoring` is false and pending callbacks are removed.

### 3.6 Data Design
`SystemStatus` is an immutable snapshot. Nothing is persisted.

| Field | Content |
| :--- | :--- |
| `batteryLevel` | Percentage, or `-1` if unknown |
| `storageUsage` | Formatted text, used / total in GB |
| `memoryUsage` | Formatted text, **available** / total in MB |
| `timestamp` | Time of the snapshot in milliseconds |

---

## 4. Implementation

### 4.1 Key Components
- **`SystemMonitorRepositoryImpl`**: Reads the metrics and owns the polling loop.
- **`GetSystemStatusUseCase`**: Starts and stops monitoring for the ViewModel.
- **`SysMonitorViewModel`**: Exposes the status and ties polling to its own lifetime.
- **`SysMonitorActivity`**: Sets up Data Binding.
- **`DateUtils`**: Formats the last update time for the layout.

### 4.2 Android APIs Used
- `android.content.Intent.ACTION_BATTERY_CHANGED` and `android.os.BatteryManager`
- `android.os.StatFs` and `android.os.Environment`
- `android.app.ActivityManager.MemoryInfo`
- `android.os.Handler`

### 4.3 Permissions & Configuration
- No permissions required.
- `:app` includes the module with `implementation project(':features:sysmonitor')`.
- `SysMonitorActivity` is declared in the manifest of the module.

### 4.4 Lifecycle Management
- Polling starts when the ViewModel is created and stops in `onCleared()`.
- Polling continues across configuration changes.

### 4.5 Error Handling
- Unknown battery level is stored as `-1` and displayed as `--`.
- If `ActivityManager` is unavailable, the memory text is `Unknown`.

---

## 5. Verification

### 5.1 Test Scenarios
- Open the screen and watch it for at least 4 seconds.
- Rotate the device while the screen is open.
- The module has no automated tests yet.

### 5.2 Expected Results
- All three cards show values, and the last update time advances every 2 seconds.
- Updates continue after rotation.

### 5.3 Known Limitations
- Polling continues while the screen is in the background, until the ViewModel is cleared.
- Metrics are read on the main thread.
- The memory card shows available RAM, while the storage card shows used space.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Android Performance Monitoring](https://developer.android.com/topic/performance)
- [Monitor the Battery Level](https://developer.android.com/training/monitoring-device-state/battery-monitoring)
