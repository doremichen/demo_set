| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-IPC-002 |
| **Title** | Hello JNI Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Hello JNI Demo Design Document

This document outlines the architecture, design, and implementation details for the **Hello JNI Demo** module (`com.adam.app.demoset.jnidemo`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how Java and C++ call each other with the Java Native Interface (JNI).

### 1.2 Scope
- Call native functions from Java, with and without parameters.
- Change instance and static fields of a Java class from C++, and call its methods.
- Register the native methods in `JNI_OnLoad`.
- Show the field values and a log of all calls.
- Out of scope: native threads, exceptions thrown from C++, and arrays or buffers.

### 1.3 Learning Objectives
- Load a native library and connect native methods with `RegisterNatives`.
- Know the difference between instance and static callbacks.
- Cache class references, field IDs, and method IDs in native code.
- Build a library with CMake, with support for 16 KB memory pages.

### 1.4 References
- [JNI Tips](https://developer.android.com/training/articles/perf-jni)
- [CMake for the NDK](https://developer.android.com/ndk/guides/cmake)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Get a greeting from C++ and show it in the log.
- **FR-02**: Add 5 and 7 in C++ and show the result in the log.
- **FR-03**: Show the CPU type (ABI) of the device, read in C++.
- **FR-04**: Let C++ change an instance field and call an instance method.
- **FR-05**: Let C++ change a static field and call a static method.
- **FR-06**: Let C++ reset the instance field and the static field.
- **FR-07**: Show the current values of both fields.

### 2.2 Non-Functional Requirements
- **NFR-01**: Look up classes, fields, and methods only once, when the library is loaded.
- **NFR-02**: Keep the UI independent of the native class. It uses only the ViewModel.
- **NFR-03**: Support devices with 16 KB memory pages.

### 2.3 Use Cases
All use cases are constants of the enum `JniUseCase`:
- **UC-01**: Get Hello (`GET_HELLO`)
- **UC-02**: Trigger Object Callback (`TRIGGER_OBJECT_CALLBACK`)
- **UC-03**: Trigger Class Callback (`TRIGGER_CLASS_CALLBACK`)
- **UC-04**: Clear Object (`CLEAR_OBJECT`)
- **UC-05**: Clear Class (`CLEAR_CLASS`)
- **UC-06**: Perform Calculation (`PERFORM_CALCULATION`)
- **UC-07**: Get System Info (`GET_SYSTEM_INFO`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoJniAct`, `JNIViewModel`, and the shared `LogAdapter`.
- **Domain**: `JniUseCase` (enum) and the interface `JniRepository`.
- **Data**: `JniRepositoryImpl` calls `NativeUtils`, the Java side of the native library.
- **Native**: `demo-native.cpp` is built as the library `demo-native`.
- C++ calls back into `NativeUtils`, which sends a local broadcast. The ViewModel receives it.
- The demo does not use Hilt. `JniUseCase` creates the repository itself.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoJniAct"] --> VM["JNIViewModel"]
    VM --> UC["JniUseCase"]
    UC --> Repo["JniRepository"]
    Repo --> NU["NativeUtils"]
    NU -->|native call| CPP["demo-native.cpp"]
    CPP -->|callback| NU
    NU -->|local broadcast| VM
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoJniAct {
        -JNIViewModel mViewModel
        -LogAdapter mLogAdapter
        -observeLog()
        -initRecycler()
    }
    class JNIViewModel {
        -MutableLiveData mLogs
        -MutableLiveData mObjData
        -MutableLiveData mClazzData
        -BroadcastReceiver mNativeReceiver
        +sayHello()
        +objectCallback()
        +classCallback()
        +clearObject()
        +clearClass()
        +performCalculation(int a, int b)
        +fetchSystemInfo()
    }
    class JniUseCase {
        <<enumeration>>
        GET_HELLO
        TRIGGER_OBJECT_CALLBACK
        TRIGGER_CLASS_CALLBACK
        CLEAR_OBJECT
        CLEAR_CLASS
        PERFORM_CALCULATION
        GET_SYSTEM_INFO
        +execute(Object[] args)* Object
    }
    class JniRepository {
        <<interface>>
        +getHello() String
        +triggerObjectCallback()
        +triggerClassCallback()
        +clearObjectData()
        +clearClassData()
        +calculateSum(int a, int b) int
        +getNativeSystemInfo() String
    }
    class JniRepositoryImpl
    class NativeUtils {
        -String mDataFromNative
        +boolean sDataFromNative$
        +init(Context context)$
        +newInstance()$ NativeUtils
        -notifyObj(String message)
        -notifyClazz(String message)$
    }
    DemoJniAct --> JNIViewModel : observes
    DemoJniAct ..> NativeUtils : init
    JNIViewModel ..> JniUseCase : executes
    JNIViewModel ..> NativeUtils : receives broadcast
    JniUseCase --> JniRepository : uses
    JniRepositoryImpl ..|> JniRepository
    JniRepositoryImpl --> NativeUtils : calls
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as JNIViewModel
    participant UC as JniUseCase
    participant NU as NativeUtils
    participant CPP as demo-native.cpp
    User->>VM: tap Obj Callback
    VM->>UC: TRIGGER_OBJECT_CALLBACK.execute()
    UC->>NU: objectCallBack() through the repository
    NU->>CPP: native call
    CPP->>NU: set mDataFromNative
    CPP->>NU: notifyObj(message)
    NU-->>VM: local broadcast with the new value
    VM->>VM: update mObjData and the log
```

### 3.5 State Management
- `mObjData` and `mClazzData` keep the texts of the two fields. `mLogs` keeps the log.
- The real values are in `NativeUtils`: one in the single instance, and one in a static field. They live as long as the process.
- The broadcast is sent asynchronously, so the screen changes a short time after the native call.

### 3.6 Data Design

| Java field | Type | After callback | After clear |
| :--- | :--- | :--- | :--- |
| `mDataFromNative` | instance, `String` | `data changed` | `unChange` |
| `sDataFromNative` | static, `boolean` | `true` | `false` |

- **Broadcast extras**: the type (`object` or `class`), the message, and the new value.
- **Native cache**: the struct `javadata_t` keeps one global class reference and the field and method IDs.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoJniAct`**: Shows the values and the log, and gives the application context to `NativeUtils`.
- **`JNIViewModel`**: Runs the use cases and receives the callbacks.
- **`JniUseCase`**: Enum with one constant for each action.
- **`NativeUtils`**: Loads the library, declares seven native methods, and has the two callback methods.
- **`demo-native.cpp`**: Implements the native methods and registers them in `JNI_OnLoad`.

### 4.2 Android APIs Used
- `System.loadLibrary()`
- JNI: `RegisterNatives`, `NewGlobalRef`, `GetFieldID`, `GetMethodID`, `CallVoidMethod`, and `CallStaticVoidMethod`
- NDK: `__android_log_print` and `__system_property_get`
- `LocalBroadcastManager`

### 4.3 Permissions & Configuration
- No permissions are needed.
- `app/CMakeLists.txt` builds the library with the linker option `max-page-size=16384`.
- `build.gradle` sets NDK 27 and the ABIs `armeabi-v7a`, `arm64-v8a`, `x86`, and `x86_64`.
- C++ finds `NativeUtils` and its members by name. If code shrinking is turned on, they need a keep rule. It is turned off now.

### 4.4 Lifecycle Handling
- The library is loaded when `NativeUtils` is used for the first time, and stays loaded until the process ends.
- The ViewModel registers the receiver in its constructor, and removes it in `onCleared()`.
- `NativeUtils` keeps only the application context, so it does not leak the Activity.

### 4.5 Error Handling
- If the class is not found or the registration fails, `JNI_OnLoad` returns -1, and loading the library fails.
- An `UnsatisfiedLinkError` is not caught, so the app crashes if the library is missing.
- The IDs of fields and methods are not checked.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Tap Say Hello, Calc (5+7), and Sys Info.
2. Tap Obj Callback, then Clear Object.
3. Tap Static Callback, then Clear Class.

### 5.2 Expected Results
1. The log shows the greeting, the result 12, and the ABI of the device.
2. The instance value changes to `data changed`, then back to `unChange`. Each step is logged.
3. The static value changes to `true`, then back to `false`. Each step is logged.

### 5.3 Known Limitations
- The screen always starts with `unChange` and `false`. If the values were changed before and the screen is opened again, the shown values are wrong until the next callback.
- `LocalBroadcastManager` is deprecated.
- The sum is not checked for overflow. The screen uses only the fixed values 5 and 7.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Support 16 KB Page Sizes](https://developer.android.com/guide/practices/page-sizes)
- Class diagram in the source folder: [class_design_diagram.puml](../app/src/main/java/com/adam/app/demoset/jnidemo/class_design_diagram.puml)
