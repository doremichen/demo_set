| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-004 |
| **Title** | Biometric Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Biometric Demo Design Document

This document outlines the architecture, design, and implementation details for the **Biometric Demo** module (`com.adam.app.demoset.biometric`) in DemoApp. It verifies the user with a fingerprint, face, or the device PIN, pattern, or password.

---

## 1. Overview

### 1.1 Purpose
Demonstrates user authentication with the AndroidX `BiometricPrompt`, including the device credential as a fallback.

### 1.2 Scope
- Check whether the device can authenticate the user.
- Show the system authentication dialog, and show its result.
- Out of scope: protecting a cryptographic key with biometrics (`CryptoObject`), and enrolling a fingerprint.

### 1.3 Learning Objectives
- Check availability with `BiometricManager.canAuthenticate()`.
- Build a `PromptInfo` that allows a strong biometric or the device credential.
- Handle the success, failure, and error callbacks.
- Map result codes to messages with an enum instead of a `switch`.

### 1.4 References
- [Biometric Authentication Guide](https://developer.android.com/identity/sign-in/biometric-auth)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show whether authentication is available, with the reason if it is not.
- **FR-02**: Enable the authenticate button only when authentication is available.
- **FR-03**: Show the authentication dialog when the user taps the button.
- **FR-04**: Show the result as status text and as a toast.

### 2.2 Non-Functional Requirements
- **NFR-01**: Accept only strong (Class 3) biometrics or the device credential.
- **NFR-02**: The app never receives biometric data. The system handles it.

### 2.3 Use Cases
- **UC-01**: Check Availability (`checkBiometricAvailability()`)
- **UC-02**: Authenticate User (`onAuthenticateClick()`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoBiometricAct` and `BiometricViewModel`, connected by Data Binding.
- The ViewModel checks availability and builds the prompt content. The Activity owns the `BiometricPrompt`, because it needs an Activity.
- `BiometricStatusStrategy` maps each result code to a message and a button state.
- The module has no Domain or Data layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoBiometricAct"] -->|button click| VM["BiometricViewModel"]
    VM -->|request event, status| UI
    VM -->|canAuthenticate| BM["BiometricManager"]
    VM --> Strategy["BiometricStatusStrategy"]
    UI -->|authenticate| Prompt["BiometricPrompt"]
    Prompt -->|callbacks| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoBiometricAct {
        -BiometricViewModel mViewModel
        -BiometricPrompt mBiometricPrompt
        -initBiometricPrompt()
        -handleAuthResult(int resId, CharSequence extra)
    }
    class BiometricViewModel {
        -MutableLiveData mAuthStatus
        -MutableLiveData mCanAuthenticate
        -MutableLiveData mAuthRequestEvent
        -PromptInfo mPromptInfo
        +getAuthStatus() LiveData
        +getCanAuthenticate() LiveData
        +getAuthRequestEvent() LiveData
        +getPromptInfo() PromptInfo
        +checkBiometricAvailability()
        +onAuthenticateClick()
        +updateStatus(String status)
        -setupBiometricPrompt()
    }
    class BiometricStatusStrategy {
        <<enumeration>>
        SUCCESS
        NO_HARDWARE
        HW_UNAVAILABLE
        NONE_ENROLLED
        SECURITY_UPDATE
        UNKNOWN
        UNEXPECTED
        +from(int result)$ BiometricStatusStrategy
        +apply(MutableLiveData authStatus, MutableLiveData canAuthenticate, Context context)
    }
    class BiometricPrompt {
        <<AndroidX>>
    }

    DemoBiometricAct --> BiometricViewModel : observes
    DemoBiometricAct --> BiometricPrompt : shows
    BiometricViewModel --> BiometricStatusStrategy : selects
```

### 3.4 Interaction Design
1. **Open**: The ViewModel checks availability. The matching `BiometricStatusStrategy` sets the status text and the button state.
2. **Request**: The user taps the button, and the ViewModel sends a request event.
3. **Authenticate**: The Activity calls `authenticate()` with the prompt content from the ViewModel.
4. **Result**: The callback updates the status text and shows a toast.

### 3.5 State Design

| Strategy | Button |
| :--- | :--- |
| `SUCCESS` | Enabled |
| `NO_HARDWARE`, `HW_UNAVAILABLE`, `NONE_ENROLLED`, `SECURITY_UPDATE` | Disabled |
| `UNKNOWN`, `UNEXPECTED` (any other code) | Disabled |

| Callback | Meaning |
| :--- | :--- |
| Succeeded | The user was verified, and the dialog closes |
| Failed | The biometric was not recognized, and the user can try again |
| Error | The dialog closes, for example after a cancel or a lockout |

### 3.6 Data Design
- The module stores no data.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoBiometricAct`**: Creates the prompt and handles its callbacks.
- **`BiometricViewModel`**: Checks availability, builds the prompt content, and holds the status.
- **`BiometricStatusStrategy`**: Maps result codes to messages.

### 4.2 Android APIs Used
- `androidx.biometric.BiometricPrompt`
- `androidx.biometric.BiometricManager`
- `ContextCompat.getMainExecutor()`

### 4.3 Permissions & Configuration
- `android.permission.USE_BIOMETRIC`
- The `androidx.biometric:biometric` library is added in `app/build.gradle`.

### 4.4 Lifecycle Management
- The Activity creates the prompt in `onCreate()`, so its callbacks connect again after a configuration change.
- Availability is checked once, when the ViewModel is created.

### 4.5 Error Handling
- An unavailable feature disables the button and shows the reason.
- An unknown result code is shown as an unexpected error.
- Authentication errors show the message from the system.

---

## 5. Verification

### 5.1 Test Scenarios
- Authenticate with an enrolled fingerprint, a wrong fingerprint, and the device PIN.
- Cancel the dialog.
- Open the screen on a device without a screen lock.
- The module has no automated tests yet.

### 5.2 Expected Results
- Each result is shown as status text and as a toast.
- Without any enrolled credential, the button is disabled and the reason is shown.

### 5.3 Known Limitations
- The AndroidX library does not support a strong biometric together with the device credential on API 28-29. The button stays disabled on these versions.
- The result only controls the UI. It does not unlock a key, so it does not protect data by itself.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [BiometricPrompt Reference](https://developer.android.com/reference/androidx/biometric/BiometricPrompt)
- [BiometricManager Reference](https://developer.android.com/reference/androidx/biometric/BiometricManager)
