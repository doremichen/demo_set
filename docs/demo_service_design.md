| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-004 |
| **Title** | Demo Service Design Document |
| **Category** | System |
| **Status** | Approved |

# Demo Service Design Document

This document outlines the architecture, design, and implementation details for the **Demo Service** module (`com.adam.app.demoset.demoService`) in DemoApp. It demonstrates started and bound services, both in the app process and in a separate process, and shows their lifecycle callbacks in an on-screen log.

---

## 1. Overview

### 1.1 Purpose
Demonstrates Android Service lifecycle management, bound services, and communication with a service in the same process or in another process.

### 1.2 Scope
- Local service: bound through a `Binder` that returns the service instance.
- Remote service: runs in the `:remote` process and is bound through a `Messenger`.
- Started service lifecycle and bound service lifecycle.
- Lifecycle logs sent to the UI by broadcast.
- Out of scope: foreground services, and AIDL (see [demo_binder_call_design.md](demo_binder_call_design.md)).

### 1.3 Learning Objectives
- Master Android Service lifecycles (`onCreate`, `onStartCommand`, `onBind`, `onUnbind`, `onDestroy`).
- Compare a local `Binder` with a `Messenger` across processes.
- Drive service actions from a ViewModel through `LiveData`.

### 1.4 References
- [Android Services Overview](https://developer.android.com/guide/components/services)
- [Bound Services Overview](https://developer.android.com/guide/components/bound-services)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Switch between local and remote service mode.
- **FR-02**: Start and stop the service of the selected mode.
- **FR-03**: Bind and unbind the service of the selected mode.
- **FR-04**: Send a request to the bound service.
- **FR-05**: Show service lifecycle callbacks and user actions in a scrolling log.
- **FR-06**: Enable only the buttons that are valid in the current state.

### 2.2 Non-Functional Requirements
- **NFR-01**: The remote service must run in a separate process.
- **NFR-02**: Dependency Injection via Hilt.
- **NFR-03**: Reactive state management via `LiveData` and Data Binding.

### 2.3 Use Cases
- **UC-01**: Start / Stop Service - runs the started service lifecycle.
- **UC-02**: Bind / Unbind Service - runs the bound service lifecycle.
- **UC-03**: Send Request - calls `LocalService.action1()` or sends `ACTION_ONE` to `RemoteService`.

---

## 3. Design

### 3.1 Design Overview
The module follows MVVM without separate Domain and Data layers:
- **View**: `DemoServiceActivity` observes requests from the ViewModel and performs them through `ServiceHelper`, because the service calls need an `Activity`.
- **ViewModel**: `ServiceMonitorViewModel` holds the UI state, the requests, and the log. It also sends requests to the bound service through `ServiceHelper`.
- **Service access**: `ServiceHelper` is a singleton that holds the selected mode and the current connection.
- **Services**: `LocalService` and `RemoteService` report their callbacks through `ServiceLogBus`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoServiceActivity"] --> VM["ServiceMonitorViewModel"]
    UI -->|start, stop, bind, unbind| Helper["ServiceHelper"]
    VM -->|switch mode, send request| Helper
    Helper -->|Binder| Local["LocalService (app process)"]
    Helper -->|Messenger| Remote["RemoteService (:remote process)"]
    Local --> Bus["ServiceLogBus"]
    Remote --> Bus
    Helper --> Bus
    Bus -->|broadcast| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoServiceActivity {
        -ServiceMonitorViewModel mViewModel
        -BroadcastReceiver mLogReceiver
        ~ServiceHelper mServiceHelper
        ~LogAdapter mLogAdapter
        -updateStartService(Boolean wouldStart)
        -updateBindService(Boolean wouldBind)
        -updateLog(List logs)
    }
    class ServiceMonitorViewModel {
        -MutableLiveData mDemoUIState
        -MutableLiveData mLogs
        -MutableLiveData mRemoteMode
        -MutableLiveData mBindRequest
        -MutableLiveData mStartService
        -ServiceHelper mServiceHelper
        +startService()
        +stopService()
        +bindService()
        +unbindService()
        +sendRequest()
        +switchServiceMode(boolean isRemote)
        +addLog(String event)
    }
    class DemoUIState {
        <<enumeration>>
        INIT
        START_SERVICE
        BIND_SERVICE
    }
    class ServiceHelper {
        -boolean mIsRemoteService
        -boolean mIsBound
        -ServiceConnection mActiveConnection
        +setRemoteServiceMode(boolean isRemoteService)
        +startService(Activity activity)
        +stopService(Activity activity)
        +bindService(Activity activity)
        +unbindService(Activity activity)
        +getLocalService() LocalService
        +getRemoteMessenger() Messenger
    }
    class LocalService {
        -IBinder mBinder
        +action1()
    }
    class RemoteService {
        +ACTION_ONE$ int
        -Messenger mMessaenger
    }
    class ServiceLogBus {
        +send(Context ctx, String msg)$
    }
    class ServiceEvent {
        -String mMessage
        -long mTime
    }
    class LogAdapter
    class ServiceModule {
        +provideLogAdapter() LogAdapter
    }

    DemoServiceActivity --> ServiceMonitorViewModel : observes
    DemoServiceActivity --> ServiceHelper : starts and binds
    DemoServiceActivity --> LogAdapter : shows log
    ServiceMonitorViewModel --> ServiceHelper : sends requests
    ServiceMonitorViewModel --> DemoUIState : holds
    ServiceMonitorViewModel --> ServiceEvent : creates
    ServiceHelper --> LocalService : binds with Binder
    ServiceHelper --> RemoteService : binds with Messenger
    LocalService --> ServiceLogBus : logs
    RemoteService --> ServiceLogBus : logs
    ServiceHelper --> ServiceLogBus : logs
    ServiceLogBus --> DemoServiceActivity : broadcasts
    ServiceModule --> LogAdapter : provides
```

### 3.4 Interaction Design
1. **Select Mode**: The toggle calls `switchServiceMode()`, which stores the mode in `ServiceHelper`.
2. **Start or Bind**: A button updates `mStartService` or `mBindRequest`. `DemoServiceActivity` observes it and calls `ServiceHelper`.
3. **Send Request**: `ServiceMonitorViewModel` calls the bound `LocalService` directly, or sends a `Message` to `RemoteService`.
4. **Log**: The service sends each callback through `ServiceLogBus`. `DemoServiceActivity` receives the broadcast and adds it to the log.

### 3.5 State Design

| State | Enabled controls |
| :--- | :--- |
| `INIT` | Mode toggle, Start, Bind |
| `START_SERVICE` | Stop |
| `BIND_SERVICE` | Unbind, Send Request |

Stop and Unbind return to `INIT`. Starting and binding at the same time is not supported.

### 3.6 Data Design
- `ServiceEvent` holds a log message and its creation time.
- The log is kept in memory by `ServiceMonitorViewModel`. Nothing is persisted.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoServiceActivity`**: Hosts Data Binding, the log list, and the log receiver.
- **`ServiceMonitorViewModel`**: Manages UI state, requests, and the log.
- **`ServiceHelper`**: Starts, stops, binds, and unbinds the service of the selected mode.
- **`LocalService`**: Returns `LocalBinder` from `onBind()` and `START_REDELIVER_INTENT` from `onStartCommand()`.
- **`RemoteService`**: Returns the binder of its `Messenger` from `onBind()`.
- **`ServiceLogBus`**: Sends log messages as broadcasts, which also works across processes.

### 4.2 Android APIs Used
- `android.app.Service`
- `android.content.ServiceConnection` with `Context.BIND_AUTO_CREATE`
- `android.os.Binder`, `android.os.Messenger`, `android.os.Handler`
- `android.content.BroadcastReceiver`

### 4.3 Permissions & Configuration
- No permissions required.
- `LocalService` and `RemoteService` are declared in the manifest. `RemoteService` uses `android:process=":remote"`.

### 4.4 Lifecycle Management
- The log receiver is registered in `onCreate()` and unregistered in `onDestroy()`.
- The log and UI state survive configuration changes in the ViewModel.
- `ServiceHelper` lives as long as the app process.

### 4.5 Error Handling
- Binding twice, or unbinding while not bound, is ignored and logged.
- A failed remote request is caught and logged as `send request failed`.

---

## 5. Verification

### 5.1 Test Scenarios
- In each mode, start and then stop the service.
- In each mode, bind the service, send a request, and unbind it.
- The module has no automated tests yet.

### 5.2 Expected Results
- Start / Stop logs `onCreate`, `onStartCommand`, and `onDestroy`.
- Bind / Unbind logs `onCreate`, `onBind`, `onUnbind`, and `onDestroy`.
- A request logs `action1 @ LocalService` or `ACTION_ONE @ Remote Service`.

### 5.3 Known Limitations
- The initial `LiveData` values trigger stop and unbind once when the screen opens, so the log starts with those entries.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Services Guide](https://developer.android.com/guide/components/services)
- [Messenger Reference](https://developer.android.com/reference/android/os/Messenger)
