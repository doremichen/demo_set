| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-NET-002 |
| **Title** | Retrofit Coroutine Demo Design Document |
| **Category** | Network |
| **Status** | Approved |

# Retrofit Coroutine Demo Design Document

This document outlines the architecture, design, and implementation details for the **Retrofit Coroutine Demo** module (`com.adam.app.demoset.coroutine`) in DemoApp. The package also contains the Simple Coroutine demo, which has its own document.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to call a REST API with Retrofit and a Kotlin `suspend` function, without blocking the screen.

### 1.2 Scope
- Load one user from the public test API JSONPlaceholder.
- Convert the JSON answer to a Kotlin data class with Gson.
- Show a progress bar, the result, or an error.
- Out of scope: other HTTP methods, login, caching, and offline data.

### 1.3 Learning Objectives
- Define an API with a Retrofit interface and a `suspend` function.
- Start a coroutine in `viewModelScope`.
- Know that Retrofit runs `suspend` calls in the background, so `Dispatchers.IO` is not needed.
- Show the loading state with Data Binding.

### 1.4 References
- [Retrofit](https://square.github.io/retrofit/)
- [Kotlin Coroutines on Android](https://developer.android.com/kotlin/coroutines)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Enter a user ID and load the user with a button.
- **FR-02**: Show the name and the email of the user.
- **FR-03**: Show a progress bar while loading.
- **FR-04**: Show a message if the ID is empty, and the error text if the request fails.
- **FR-05**: Close the screen with a button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not block the main thread during the request.
- **NFR-02**: Create the Retrofit client only once, on first use.
- **NFR-03**: Cancel the request when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Load User (`RetrofitViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoRetrofitCoroutineAct` and `RetrofitViewModel`, connected with Data Binding.
- **Network**: `RetrofitClient` (Kotlin `object`) creates the `ApiService`.
- **Model**: `User` has the ID, the name, and the email.
- The ViewModel calls the API directly. There is no repository, no domain layer, and no Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoRetrofitCoroutineAct"] --> VM["RetrofitViewModel"]
    VM --> Client["RetrofitClient"]
    Client --> API["ApiService"]
    API -->|HTTPS| Server["jsonplaceholder.typicode.com"]
    API -->|User| VM
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoRetrofitCoroutineAct {
        -setupSystemBars()
        -initListeners()
    }
    class RetrofitViewModel {
        +MutableLiveData userId
        +LiveData isLoading
        +LiveData resultDisplay
        +loadUserData()
    }
    class RetrofitClient {
        <<object>>
        +ApiService apiService
    }
    class ApiService {
        <<interface>>
        +getUser(int id) User
    }
    class User {
        +int id
        +String name
        +String email
    }
    DemoRetrofitCoroutineAct --> RetrofitViewModel : data binding
    RetrofitViewModel ..> RetrofitClient : uses
    RetrofitClient --> ApiService : creates
    ApiService ..> User : returns
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User as Person
    participant UI as DemoRetrofitCoroutineAct
    participant VM as RetrofitViewModel
    participant API as ApiService
    participant Server
    User->>UI: enter an ID, tap Load Data
    UI->>VM: loadUserData()
    VM-->>UI: show the progress bar
    VM->>API: getUser(id)
    Note over VM,API: the coroutine waits, the main thread is free
    API->>Server: GET users/id
    alt success
        Server-->>API: JSON
        API-->>VM: User
        VM-->>UI: name and email
    else error
        API-->>VM: exception
        VM-->>UI: error text
    end
    VM-->>UI: hide the progress bar
```

### 3.5 State Management
- `userId` uses two-way binding with the input field.
- `isLoading` controls the progress bar. `resultDisplay` has the text for the result, the progress message, or the error.
- The button stays active during a request, so several requests can run at the same time.

### 3.6 Data Design
- **Request**: `GET https://jsonplaceholder.typicode.com/users/{id}`. The test server has users 1 to 10.
- **Answer**: JSON. Only `id`, `name`, and `email` are used. Gson ignores the other fields.
- Nothing is saved on the device.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoRetrofitCoroutineAct`**: Sets up Data Binding, the system bars, and the exit button.
- **`RetrofitViewModel`**: Checks the input, starts the request, and creates the texts.
- **`RetrofitClient`**: Creates Retrofit with the base URL and the Gson converter.
- **`ApiService`**: Retrofit interface with one `GET` method.
- **`User`**: Data class for the answer.

### 4.2 Android APIs Used
- Retrofit 2.9.0 with `GsonConverterFactory`, and the OkHttp version that Retrofit includes
- `viewModelScope` and Kotlin `suspend` functions
- `AndroidViewModel`, `LiveData`, and Data Binding

### 4.3 Permissions & Configuration
- Manifest: `INTERNET`.
- The base URL is written in `RetrofitClient`.
- The time limits are the default values of OkHttp (10 seconds each to connect, read, and write).

### 4.4 Lifecycle Handling
- `viewModelScope` cancels the request when the screen is closed.
- The ViewModel keeps the request and the result during a configuration change.

### 4.5 Error Handling
- An empty ID shows a message without a request.
- A number that is too large for an `int` is ignored without a message.
- All exceptions of the request are caught. An unknown ID shows the HTTP 404 error, and a missing network shows the error text of the system.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Enter 1 and tap Load Data.
2. Tap Load Data with an empty field.
3. Enter 99 and tap Load Data.
4. Turn on airplane mode and load user 1.

### 5.2 Expected Results
1. The progress bar is shown, then the name and the email of the user.
2. A message asks for a valid user ID.
3. An HTTP 404 error is shown.
4. A network error is shown, and the app does not crash.

### 5.3 Known Limitations
- If the user taps the button several times, an older answer can replace a newer one.
- Error texts come from the libraries and are not translated.
- The demo needs an internet connection and the public test server.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [JSONPlaceholder](https://jsonplaceholder.typicode.com/)
- [ViewModel Scope](https://developer.android.com/topic/libraries/architecture/coroutines)
