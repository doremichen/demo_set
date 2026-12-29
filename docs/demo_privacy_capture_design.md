| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-005 |
| **Title** | Privacy Capture Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Privacy Capture Demo Design Document

This document outlines the architecture, design, and implementation details for the **Privacy Capture Demo** module (`com.adam.app.demoset.privacy`) in DemoApp. It detects screenshots and screen recording, and can block both. The app menu shows it as "Screen Recording Detection".

---

## 1. Overview

### 1.1 Purpose
Demonstrates two ways to protect sensitive content on the screen: detecting a capture and hiding the content, and blocking the capture with `FLAG_SECURE`.

### 1.2 Scope
- Detect screenshots (API 34+).
- Detect that the app is visible in a screen recording (API 35+).
- Cover the sensitive content after a detection.
- Turn `FLAG_SECURE` on and off.
- Out of scope: detection on versions before API 34.

### 1.3 Learning Objectives
- Register and unregister the capture callbacks of the system.
- Select an implementation for each Android version with the Strategy pattern.
- Compare detecting a capture with blocking it.

### 1.4 References
- [Screenshot Detection Guide](https://developer.android.com/about/versions/14/features/screenshot-detection)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Start and stop the detection with buttons.
- **FR-02**: On a detection, change the status, cover the sensitive content, and show a dialog.
- **FR-03**: Let the user clear the detected status.
- **FR-04**: Block screenshots and recordings while the secure switch is on.

### 2.2 Non-Functional Requirements
- **NFR-01**: Use each capture API only on versions that support it.
- **NFR-02**: Unregister the callbacks when the Activity is destroyed.
- **NFR-03**: Inject the use case with Hilt.

### 2.3 Use Cases
- **UC-01**: Monitor Screen Capture (`MonitorScreenCaptureUseCase`)
- **UC-02**: Block Screen Capture (`PrivacyCaptureActivity`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `PrivacyCaptureActivity` and `PrivacyViewModel`, connected by Data Binding.
- **Domain**: `MonitorScreenCaptureUseCase` forwards capture events while monitoring is on. The detection strategies are also in this package.
- The Activity registers the strategies, because the system callbacks need an Activity. Detected events go from the Activity to the ViewModel and through the use case back to the ViewModel state.

### 3.2 Architecture
```mermaid
graph TD
    UI["PrivacyCaptureActivity"] -->|register, unregister| S34["Api34DetectionStrategy"]
    UI -->|register, unregister| S35["Api35DetectionStrategy"]
    S34 -->|screenshot| UI
    S35 -->|recording state| UI
    UI -->|report event| VM["PrivacyViewModel"]
    VM --> UC["MonitorScreenCaptureUseCase"]
    UC -->|callback| VM
    VM -->|status, secure switch| UI
    UI --> Flag["Window FLAG_SECURE"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class PrivacyCaptureActivity {
        -PrivacyViewModel mViewModel
        -List mStrategies
        -initStrategies()
        -handleDetectionEvent(boolean active)
        -startMonitoringFlow()
        -stopMonitoringFlow()
    }
    class PrivacyViewModel {
        -MonitorScreenCaptureUseCase mMonitorUseCase
        -MutableLiveData mIsCaptured
        -MutableLiveData mIsSecureFlagEnabled
        -MutableLiveData mIsMonitoring
        +startMonitoring()
        +stopMonitoring()
        +reportCaptureStatus(boolean isCaptured)
        +setCaptured(boolean captured)
        +getIsCaptured() LiveData
        +getIsMonitoring() LiveData
        +getIsSecureFlagEnabled() MutableLiveData
    }
    class MonitorScreenCaptureUseCase {
        -Callback mCallback
        +start(Callback callback)
        +stop()
        +processCaptureEvent(boolean isCaptured)
    }
    class IPrivacyDetectionStrategy {
        <<interface>>
        +register(Activity activity, DetectionCallback callback)
        +unregister(Activity activity)
    }
    class DetectionCallback {
        <<interface>>
        +onPrivacyEventDetected(boolean active)
    }
    class Api34DetectionStrategy
    class Api35DetectionStrategy

    PrivacyCaptureActivity --> PrivacyViewModel : observes and reports
    PrivacyCaptureActivity --> IPrivacyDetectionStrategy : registers
    PrivacyViewModel --> MonitorScreenCaptureUseCase : uses
    IPrivacyDetectionStrategy <|.. Api34DetectionStrategy : implements
    IPrivacyDetectionStrategy <|.. Api35DetectionStrategy : implements
    IPrivacyDetectionStrategy --> DetectionCallback : reports to
```

### 3.4 Interaction Design
1. **Start**: The ViewModel starts the use case, and the Activity registers every strategy that the Android version supports.
2. **Detect**: A strategy reports an event. The Activity passes it to the ViewModel and shows a dialog.
3. **Protect**: The status changes, and a cover hides the sensitive content.
4. **Clear**: The user taps "Clear Status", or on API 35+ the recording ends.
5. **Block**: The secure switch adds or removes `FLAG_SECURE` on the window. It works without starting the detection.

### 3.5 State Design

| Android version | Screenshot | Recording |
| :--- | :--- | :--- |
| Before API 34 | Not detected | Not detected |
| API 34 | Detected | Not detected |
| API 35+ | Detected | Detected, including its end |

- A screenshot is a single event without an end, so its status stays until it is cleared.

### 3.6 Data Design
- The module stores no data. The sensitive content is a fixed sample text.

---

## 4. Implementation

### 4.1 Key Components
- **`PrivacyCaptureActivity`**: Registers the strategies, shows the dialog, and sets the window flag.
- **`PrivacyViewModel`**: Holds the capture, monitoring, and secure switch states.
- **`MonitorScreenCaptureUseCase`**: Forwards events only while monitoring is on.
- **`Api34DetectionStrategy`**: Detects screenshots.
- **`Api35DetectionStrategy`**: Detects changes of the recording state.

### 4.2 Android APIs Used
- `Activity.registerScreenCaptureCallback()` (API 34+)
- `WindowManager.addScreenRecordingCallback()` (API 35+)
- `WindowManager.LayoutParams.FLAG_SECURE`

### 4.3 Permissions & Configuration
- `android.permission.DETECT_SCREEN_CAPTURE`
- `android.permission.DETECT_SCREEN_RECORDING`
- Both are granted at installation.

### 4.4 Lifecycle Management
- `onDestroy()` stops the detection if it is running. After a configuration change, the user must start it again.
- The secure switch state is kept in the ViewModel and applied again to the new window.

### 4.5 Error Handling
- The API 35 registration, and the unregistration of both strategies, catch exceptions and write them to Logcat.

---

## 5. Verification

### 5.1 Test Scenarios
- On API 34 and API 35+, start the detection and take a screenshot.
- On API 35+, start the detection, then start and stop a screen recording.
- Turn on the secure switch, and try a screenshot and a recording.
- The module has no automated tests yet.

### 5.2 Expected Results
- A detection changes the status, covers the content, and shows the dialog.
- On API 35+, the status returns to safe when the recording ends.
- With the secure switch on, screenshots are blocked and the recording shows no content.

### 5.3 Known Limitations
- The screenshot callback reports only that a capture happened. The image already contains the content.
- The system does not call the screenshot callback while `FLAG_SECURE` is set.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Activity.ScreenCaptureCallback Reference](https://developer.android.com/reference/android/app/Activity.ScreenCaptureCallback)
- [WindowManager Reference](https://developer.android.com/reference/android/view/WindowManager)
