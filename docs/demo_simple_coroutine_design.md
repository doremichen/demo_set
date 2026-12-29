| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-014 |
| **Title** | Simple Coroutine Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Simple Coroutine Demo Design Document

This document outlines the architecture, design, and implementation details for the **Simple Coroutine Demo** module (`com.adam.app.demoset.coroutine`) in DemoApp. The same package also holds the Retrofit Coroutine demo, which is described in [demo_retrofit_coroutine_design.md](demo_retrofit_coroutine_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to run two background tasks at the same time with Kotlin coroutines and combine their results.

### 1.2 Scope
- Load data from two simulated sources in parallel.
- Show the combined result.
- Out of scope: real network or database access.

### 1.3 Learning Objectives
- Start a coroutine with `viewModelScope`.
- Run tasks in parallel with `async` and `await`.
- Write `suspend` functions, and wait with `delay()` without blocking a thread.
- Send a result from a background thread with `postValue()`.

### 1.4 References
- [Kotlin Coroutines on Android](https://developer.android.com/kotlin/coroutines)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Load data from two sources when the user taps the load button.
- **FR-02**: Show both results together when both sources have finished.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not block the main thread while loading.
- **NFR-02**: The total time is that of the slower source (about 2 seconds), not the sum of both.
- **NFR-03**: Cancel the loading when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Load Data in Parallel (`MainViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoSimpleCoroutineAct` with `MainViewModel`, created by `MainViewModelFactory`.
- The two data sources are private `suspend` functions in the ViewModel. The module has no Domain or Data layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoSimpleCoroutineAct"] -->|loadData| VM["MainViewModel"]
    Factory["MainViewModelFactory"] -->|creates| VM
    VM --> Scope["viewModelScope on Dispatchers.IO"]
    Scope -->|async| S1["fetchFromSource1: 1 second"]
    Scope -->|async| S2["fetchFromSource2: 2 seconds"]
    S1 --> Result["LiveData result"]
    S2 --> Result
    Result -->|observed by| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoSimpleCoroutineAct {
        -ActivityDemoSimpleCoroutingBinding mBinding
        #onCreate(Bundle savedInstanceState)
    }
    class MainViewModelFactory {
        -Context context
        +create(Class modelClass) ViewModel
    }
    class MainViewModel {
        -Context mContext
        -MutableLiveData _result
        +result MutableLiveData
        +loadData()
        -fetchFromSource1() String
        -fetchFromSource2() String
    }

    DemoSimpleCoroutineAct --> MainViewModelFactory : uses
    MainViewModelFactory --> MainViewModel : creates
    DemoSimpleCoroutineAct --> MainViewModel : observes
```

### 3.4 Interaction Design
1. The user taps the load button, and the Activity calls `loadData()`.
2. The ViewModel launches a coroutine on `Dispatchers.IO` and starts both sources with `async`.
3. The coroutine waits for both results with `await()` and combines them into one text.
4. `postValue()` sends the text to the main thread, and the Activity shows it.

### 3.5 State Design
- The only state is the result text in `LiveData`. There is no separate loading or error state.

### 3.6 Data Design
- Both sources return a fixed text from `strings.xml` after a delay. Nothing is stored.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoSimpleCoroutineAct`**: Handles the buttons and shows the result.
- **`MainViewModel`**: Runs the coroutines and holds the result.
- **`MainViewModelFactory`**: Passes the application context to the ViewModel.

### 4.2 Android APIs Used
- `androidx.lifecycle.viewModelScope`
- `kotlinx.coroutines`: `launch`, `async`, `delay`, and `Dispatchers.IO`
- `androidx.lifecycle.MutableLiveData`

### 4.3 Permissions & Configuration
- No permission is needed.

### 4.4 Lifecycle Management
- `viewModelScope` cancels the coroutine when the ViewModel is cleared.
- The ViewModel holds only the application context, so it does not leak the Activity.
- The result is kept after a configuration change.

### 4.5 Error Handling
- The simulated sources cannot fail, so the demo has no error handling.
- `MainViewModelFactory` throws `IllegalArgumentException` for an unknown ViewModel class.

---

## 5. Verification

### 5.1 Test Scenarios
- Tap the load button and measure the time until the result appears.
- Leave the screen while loading.
- The module has no automated tests yet.

### 5.2 Expected Results
- Both results appear together after about 2 seconds, and the screen stays responsive.
- Leaving the screen while loading causes no crash.

### 5.3 Known Limitations
- The text "loading..." is shown before the user taps the button.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [ViewModelScope Guide](https://developer.android.com/topic/libraries/architecture/coroutines)
- [Composing Suspending Functions](https://kotlinlang.org/docs/composing-suspending-functions.html)
