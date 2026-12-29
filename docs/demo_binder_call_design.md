| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-IPC-003 |
| **Title** | Binder Call Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Binder Call Demo Design Document

This document outlines the architecture, design, and implementation details for the **Binder Call Demo** module (`com.adam.app.demoset.binder`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates two ways to call a service in another process: AIDL and `Messenger`. Both add two numbers and return the result with a callback.

### 1.2 Scope
- Bind two services that run in the process `:remote`.
- Send two numbers with AIDL or with a `Messenger`, and show the result.
- Send a `Parcelable` object with AIDL. The service shows it in a notification.
- Show a log of the connection and the calls.
- Out of scope: access control, and a custom Binder without AIDL.

### 1.3 Learning Objectives
- Define AIDL interfaces, a callback interface, and a `Parcelable` type.
- Manage callbacks of other processes with `RemoteCallbackList`.
- Send messages with `Messenger`, and get the answer with `replyTo`.
- Know that AIDL calls run on Binder threads, while a `Messenger` handles one message after another.

### 1.4 References
- [Bound Services](https://developer.android.com/develop/background-work/services/bound-services)
- [AIDL](https://developer.android.com/develop/background-work/services/aidl)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Connect to both services when the screen opens.
- **FR-02**: Choose AIDL (default) or Messenger with two buttons.
- **FR-03**: Enter two numbers and send them to the selected service. An empty field counts as 0.
- **FR-04**: Show the result of the service.
- **FR-05**: With AIDL, also send a data object. The service shows it in a notification.
- **FR-06**: Log each step and scroll to the newest entry.

### 2.2 Non-Functional Requirements
- **NFR-01**: Run both services in a separate process.
- **NFR-02**: Use the same calls in the ViewModel for both ways.
- **NFR-03**: Do not crash the service if the sum is too large. It returns -1.

### 2.3 Use Cases
- **UC-01**: Bind Services (`DemoBinderAct`)
- **UC-02**: Select Binder Type (`BinderViewModel`)
- **UC-03**: Add with AIDL (`BinderType.AIDL`)
- **UC-04**: Add with Messenger (`BinderType.MESSENGER`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoBinderAct`, `BinderViewModel`, and the shared `LogAdapter`.
- **Client strategy**: The enum `BinderType` has one constant for each way. Each constant keeps its connection, its proxy, and its callback.
- **Services**: `MyAidlService` and `MyMessengerService` run in the process `:remote`.
- The Activity binds the services. The ViewModel only runs the calls.
- The demo has no domain or data layer, and does not use Hilt.
- An older version of the screen, `binder.legacy.DemoBinderAct`, is still in the code. The menu of the app does not open it.

### 3.2 Architecture
```mermaid
graph TD
    subgraph App["App process"]
        UI["DemoBinderAct"] --> VM["BinderViewModel"]
        VM --> Type["BinderType"]
        UI -->|bind| Type
    end
    subgraph Remote["Process :remote"]
        Aidl["MyAidlService"]
        Msgr["MyMessengerService"]
    end
    Type -->|IMyAidlInterface| Aidl
    Aidl -->|IMyAidlCBInterface| Type
    Type -->|Message| Msgr
    Msgr -->|replyTo| Type
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoBinderAct {
        -BinderViewModel mViewModel
        -LogAdapter mLogAdapter
        -observerLog()
        -initRecycler()
        -binderMyService(Context context, Class target, ServiceConnection connection)
    }
    class BinderViewModel {
        -MutableLiveData mResultC
        -MutableLiveData mOperationLogs
        +MutableLiveData mInputA
        +MutableLiveData mInputB
        -BinderType mBinderType
        +setBinderType(BinderType type)
        +onAIDLCall()
        +onMessengerCall()
        +onExecuteCall()
    }
    class BinderType {
        <<enumeration>>
        AIDL
        MESSENGER
        +setCallback(Callback callback)*
        +execute(int a, int b)*
        +getConnect()* ServiceConnection
    }
    class Callback {
        <<interface>>
        +result(int value)
        +showLog(String message)
    }
    class IMyAidlInterface {
        <<interface>>
        +registerServiceCB(IMyAidlCBInterface callBack)
        +unregisterServiceCB(IMyAidlCBInterface callBack)
        +add(int a, int b)
        +sendRequest(MyBinderData data)
    }
    class MyAidlService {
        -ServiceStub mSvrStub
        +add(int a, int b) int
    }
    class MyMessengerService {
        -Messenger mMessenger
    }
    class MyBinderData {
        -String mMsg
    }
    DemoBinderAct --> BinderViewModel : observes
    DemoBinderAct ..> BinderType : getConnect
    BinderViewModel --> BinderType : executes
    BinderViewModel ..|> Callback
    BinderType --> Callback : result
    BinderType ..> IMyAidlInterface : AIDL
    BinderType ..> MyMessengerService : Message
    MyAidlService ..> IMyAidlInterface : implements in ServiceStub
    IMyAidlInterface ..> MyBinderData
```

### 3.4 Interaction Design

AIDL:
```mermaid
sequenceDiagram
    actor User
    participant VM as BinderViewModel
    participant Type as BinderType.AIDL
    participant Svc as MyAidlService
    User->>VM: onExecuteCall()
    VM->>Type: execute(a, b)
    Type->>Svc: add(a, b)
    Note over Type,Svc: the main thread waits
    Svc->>Type: result(sum) with the callback
    Type->>VM: result(sum)
    Svc-->>Type: add returns
    Type->>Svc: sendRequest(data)
    Svc->>Svc: show a notification
```

Messenger:
```mermaid
sequenceDiagram
    actor User
    participant VM as BinderViewModel
    participant Type as BinderType.MESSENGER
    participant Svc as MyMessengerService
    User->>VM: onExecuteCall()
    VM->>Type: execute(a, b)
    Type->>Svc: Message ACTION_ADD with replyTo
    Type-->>VM: returns directly
    Svc->>Type: Message ACTION_REPLY_RESULT
    Type->>VM: result(sum)
```

### 3.5 State Management
- `mInputA` and `mInputB` use two-way binding. `mResultC` and `mOperationLogs` update the screen.
- `mBinderType` is the selected way. A new ViewModel always starts with AIDL.
- The enum constants live as long as the process. They keep the proxy and the callback also after the screen is closed.
- The AIDL callback arrives on the main thread, because this thread is waiting for `add()`. This is why `setValue()` works in `result()`.

### 3.6 Data Design

| Way | Request | Answer |
| :--- | :--- | :--- |
| AIDL | `add(a, b)` and `sendRequest(MyBinderData)` | `result(c)` of `IMyAidlCBInterface` |
| Messenger | `what = ACTION_ADD`, `arg1`, `arg2`, `replyTo` | `what = ACTION_REPLY_RESULT`, `arg1` |

- `MyBinderData` is a `Parcelable` with one text.
- The result -1 means that the sum is too large.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoBinderAct`**: Binds and unbinds the services, and shows the log.
- **`BinderViewModel`**: Checks the input and runs the selected `BinderType`. It implements `BinderType.Callback`.
- **`BinderType`**: Hides the difference between AIDL and Messenger.
- **`MyAidlService`**: Implements the AIDL interface in the inner class `ServiceStub`, and keeps the callbacks in a `RemoteCallbackList`.
- **`MyMessengerService`**: Handles the messages with a `Handler` on the main thread of its process.

### 4.2 Android APIs Used
- `bindService()` with `BIND_AUTO_CREATE` and `BIND_ALLOW_OOM_MANAGEMENT`
- AIDL, `RemoteCallbackList`, and `Parcelable`
- `Messenger`, `Handler`, and `Message.replyTo`
- `Binder.clearCallingIdentity()` and `restoreCallingIdentity()`

### 4.3 Permissions & Configuration
- Both services use `android:process=":remote"` and `exported="true"`, without a permission.
- `buildFeatures.aidl` is turned on in `build.gradle`.
- The notification needs `POST_NOTIFICATIONS` on API 33+. This screen does not request it.

### 4.4 Lifecycle Handling
- The services are bound in `onCreate()`. `onDestroy()` tries to unbind them.
- `getConnect()` creates a new `ServiceConnection` for each call, so `onDestroy()` does not unbind the connection that was used in `onCreate()`. See [Known Limitations](#53-known-limitations).
- If the remote process stops, the proxy is set to null. The system connects again when the service is restarted.

### 4.5 Error Handling
- If the service is not connected, a message is written to the log.
- Numbers that do not fit in an `int` are caught, and the error is written to the log.
- A `RemoteException` is only written to Logcat.
- The service returns -1 if the sum is too large. The screen shows -1 without an explanation.

---

## 5. Verification

### 5.1 Test Scenarios
`DemoBinderActTest` has three tests for `BinderViewModel`: the start values, the result, and the log. The Binder calls have no automated tests. Manual checks:
1. Open the screen.
2. Enter 3 and 4, and tap Send Binder Request.
3. Select Messenger and send again.
4. Enter 2147483647 and 1, and send.
5. Close the screen.

### 5.2 Expected Results
1. The log shows that the AIDL service is connected.
2. The result is 7. A notification shows the data if notifications are allowed.
3. The result is 7. No new notification is shown.
4. The result is -1.
5. The services are unbound and the screen closes. This check fails now, see below.

### 5.3 Known Limitations
- Closing the screen crashes the app. `onDestroy()` unbinds a new connection object, and Android throws `IllegalArgumentException` ("Service not registered").
- The connection of the Messenger service is not shown in the log at the start, because its callback is set only after the user selects Messenger.
- The AIDL call blocks the main thread until the service has answered.
- The input fields accept only positive numbers.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Messenger](https://developer.android.com/reference/android/os/Messenger)
- [RemoteCallbackList](https://developer.android.com/reference/android/os/RemoteCallbackList)
