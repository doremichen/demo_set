| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-006 |
| **Title** | Private Space Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Private Space Demo Design Document

This document outlines the architecture, design, and implementation details for the **Private Space Demo** module (`com.adam.app.demoset.privatespace`) in DemoApp. It is a separate library module, `:features:privatespace`, which shows the profile the app runs in and protects sample chat messages.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how an app can find out which user profile it runs in, such as the Android 15 private space, and remove sensitive data from memory when a profile is locked.

### 1.2 Scope
- Show the user ID, profile type, quiet mode, and storage path of the current profile.
- Remove confidential chat messages from memory, by button or when a profile becomes unavailable.
- Turn `FLAG_SECURE` on and off.
- Out of scope: creating, locking, or unlocking a private space, and listing its apps with `LauncherApps`.

### 1.3 Learning Objectives
- Read profile information from `UserManager`.
- Listen to profile broadcasts with a receiver registered in code.
- Structure a feature module with Clean Architecture and Hilt.
- Use one enum as a set of use cases (`RULE-PAT-01`).

### 1.4 References
- [Android 15 Private Space](https://developer.android.com/about/versions/15/features#private-space)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)
- Project [README.md](../README.md), section "Private Space Architecture"

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the user ID, profile type, quiet mode status, and storage path.
- **FR-02**: Show an error message when the profile information cannot be read.
- **FR-03**: Replace the content of confidential messages when the user taps the purge button.
- **FR-04**: Do the same when the system reports that a profile is unavailable.
- **FR-05**: Restore the sample messages with the reset button.
- **FR-06**: Block screenshots and recordings while the secure switch is on.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the feature in its own Gradle module.
- **NFR-02**: Select the detection for the Android version in one place, with Hilt.
- **NFR-03**: Unregister the receiver when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Show Profile Status (`GET_STATUS`, `OBSERVE_STATUS`)
- **UC-02**: Show Chat Messages (`GET_CHAT_MESSAGES`)
- **UC-03**: Purge or Reset Messages (`PURGE_DATA`, `RESET_DATA`)
- **UC-04**: Monitor Profile Changes (`REGISTER_MONITOR`, `UNREGISTER_MONITOR`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `PrivateSpaceActivity`, `PrivateSpaceViewModel`, and `ChatAdapter`.
- **Domain**: `PrivateSpaceUseCaseSet` (one enum constant for each use case), `PrivateSpaceUseCaseHandler`, `IPrivateSpaceRepository`, and the models.
- **Data**: `PrivateSpaceRepositoryImpl`, the detection strategies, and `ProfileStateReceiver`.
- **DI**: `PrivateSpaceModule` selects the strategy by Android version and binds the Repository.
- Hilt cannot inject into an enum, so the handler receives the Repository and passes it to the enum.

### 3.2 Architecture
```mermaid
graph TD
    UI["PrivateSpaceActivity"] --> VM["PrivateSpaceViewModel"]
    VM --> Handler["PrivateSpaceUseCaseHandler"]
    Handler --> UC["PrivateSpaceUseCaseSet"]
    UC --> IRepo["IPrivateSpaceRepository"]
    Repo["PrivateSpaceRepositoryImpl"] -->|implements| IRepo
    Repo --> Strategy["IProfileDetectionStrategy"]
    Strategy --> UM["UserManager"]
    System["Profile broadcasts"] --> Receiver["ProfileStateReceiver"]
    Receiver -->|profile changed| Repo
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class PrivateSpaceActivity {
        -PrivateSpaceViewModel mViewModel
        -ChatAdapter mChatAdapter
        -setupChatList()
        -observeViewModel()
    }
    class PrivateSpaceViewModel {
        -PrivateSpaceUseCaseHandler mUseCaseHandler
        +getProfileInfoLiveData() LiveData
        +getProfileInfo() ProfileSpaceInfo
        +getChatMessages() LiveData
        +getFlagSecureEnabled() MutableLiveData
        +getToastMessageResId() LiveData
        +purgeData()
        +resetData()
    }
    class PrivateSpaceUseCaseHandler {
        +handle(PrivateSpaceUseCaseSet type) R
    }
    class PrivateSpaceUseCaseSet {
        <<enumeration>>
        GET_STATUS
        OBSERVE_STATUS
        GET_CHAT_MESSAGES
        PURGE_DATA
        RESET_DATA
        REGISTER_MONITOR
        UNREGISTER_MONITOR
        +init(IPrivateSpaceRepository repository)$
        +execute()* Object
    }
    class IPrivateSpaceRepository {
        <<interface>>
        +getProfileSpaceInfo() ProfileSpaceInfo
        +getProfileSpaceLiveData() LiveData
        +getChatMessagesLiveData() LiveData
        +purgeSensitiveMemoryCache()
        +resetDemoMessages()
        +registerProfileStateReceiver()
        +unregisterProfileStateReceiver()
    }
    class PrivateSpaceRepositoryImpl {
        -IProfileDetectionStrategy mDetectionStrategy
        -ProfileStateReceiver mProfileReceiver
        -List mCachedMessages
        +onProfileStateChanged(String action)
    }
    class IProfileDetectionStrategy {
        <<interface>>
        +detectProfileSpace(Context context) ProfileSpaceInfo
    }
    class Android15PrivateSpaceStrategy
    class LegacyProfileStrategy
    class ProfileStateReceiver {
        +addListener(OnProfileStateChangeListener listener)
        +removeListener(OnProfileStateChangeListener listener)
        +register(Context context)
        +unregister(Context context)
    }
    class OnProfileStateChangeListener {
        <<interface>>
        +onProfileStateChanged(String action)
    }
    class ProfileSpaceInfo {
        -int mUserId
        -boolean mIsPrivateSpace
        -boolean mIsQuietModeEnabled
        -String mStorageDirectoryPath
        -ProfileType mProfileType
        -String mErrorMessage
    }
    class ChatMessage {
        -String mId
        -String mContent
        -boolean mIsConfidential
        +sanitizeContent(String sanitizedText)
    }

    PrivateSpaceActivity --> PrivateSpaceViewModel : observes
    PrivateSpaceViewModel --> PrivateSpaceUseCaseHandler : uses
    PrivateSpaceUseCaseHandler --> PrivateSpaceUseCaseSet : runs
    PrivateSpaceUseCaseSet --> IPrivateSpaceRepository : calls
    IPrivateSpaceRepository <|.. PrivateSpaceRepositoryImpl : implements
    OnProfileStateChangeListener <|.. PrivateSpaceRepositoryImpl : implements
    PrivateSpaceRepositoryImpl --> IProfileDetectionStrategy : detects with
    PrivateSpaceRepositoryImpl --> ProfileStateReceiver : listens to
    PrivateSpaceRepositoryImpl --> ChatMessage : holds
    IProfileDetectionStrategy <|.. Android15PrivateSpaceStrategy : implements
    IProfileDetectionStrategy <|.. LegacyProfileStrategy : implements
    IProfileDetectionStrategy --> ProfileSpaceInfo : creates
    ProfileStateReceiver --> OnProfileStateChangeListener : notifies
```

### 3.4 Interaction Design
1. **Open**: The ViewModel registers the receiver. The Repository detects the profile and creates the sample messages.
2. **Purge**: The Repository replaces the content of confidential messages with a placeholder.
3. **Profile Change**: The receiver tells the Repository, which detects the profile again. If a profile became unavailable, it also purges the messages.
4. **Reset**: The Repository creates the sample messages again.
5. **Close**: The ViewModel unregisters the receiver.

### 3.5 State Design

| Profile type | Android version | Condition |
| :--- | :--- | :--- |
| `PRIVATE_SPACE` | API 35+ | `isPrivateProfile()` returns true |
| `MAIN_PROFILE` | API 35+ | User ID is 0 |
| `WORK_PROFILE` | API 35+ | Any other user |
| `LEGACY_MAIN` | Before API 35 | User ID is 0 |
| `MANAGED_PROFILE_LEGACY` | Before API 35 | Any other user |

### 3.6 Data Design
- **`ProfileSpaceInfo`**: Immutable profile data, created with a builder.
- **`ChatMessage`**: One sample message. Two of the three are confidential.
- All data is kept in memory. Nothing is stored.

---

## 4. Implementation

### 4.1 Key Components
- **`PrivateSpaceUseCaseSet`**: Contains all use cases of the module.
- **`PrivateSpaceUseCaseHandler`**: Connects the Hilt Repository to the enum.
- **`PrivateSpaceRepositoryImpl`**: Holds the profile status and messages.
- **`Android15PrivateSpaceStrategy`**: Detects the private space by calling `isPrivateProfile()` through reflection.
- **`LegacyProfileStrategy`**: Separates only the main user from other users.
- **`ProfileStateReceiver`**: Receives the profile broadcasts.

### 4.2 Android APIs Used
- `android.os.UserManager.isQuietModeEnabled()`
- `android.os.UserManager.isPrivateProfile()` (hidden system API, called through reflection)
- `android.os.Process.myUserHandle()`
- Broadcasts `PROFILE_AVAILABLE`, `PROFILE_UNAVAILABLE`, `MANAGED_PROFILE_AVAILABLE`, and `MANAGED_PROFILE_UNAVAILABLE`
- `WindowManager.LayoutParams.FLAG_SECURE`

### 4.3 Permissions & Configuration
- No permission is needed.
- `PrivateSpaceActivity` is declared in the manifest of the library module and is not exported.
- The `:app` module depends on `:features:privatespace`.

### 4.4 Lifecycle Management
- The receiver is registered from the ViewModel constructor until `onCleared()`, with the application context.
- The Repository is a singleton, so purged messages stay purged when the screen is opened again.

### 4.5 Error Handling
- If reading the profile fails, the error text is shown on the screen, and the profile is treated as not private.
- Using the enum before it has a Repository throws an exception with a clear message.

---

## 5. Verification

### 5.1 Test Scenarios
- Open the screen in the main profile, in a work profile, and in a private space on Android 15.
- Purge and reset the messages.
- Pause a work profile while the screen is open in the main profile.
- Turn on the secure switch, and take a screenshot.
- The module has no automated tests yet.

### 5.2 Expected Results
- The dashboard shows the correct profile type and storage path.
- After a purge, confidential messages show the placeholder, and the normal message does not change.
- With the secure switch on, screenshots are blocked.

### 5.3 Known Limitations
- `isPrivateProfile()` is not part of the public SDK, so the system may refuse the call. The private space is then shown as a work profile, with an error message.
- The system sends the profile broadcasts to the primary user. The app inside a private space does not receive them, so only the app in the main profile purges its messages.
- Before API 35, all profiles other than the main user are shown as managed profiles.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [UserManager Reference](https://developer.android.com/reference/android/os/UserManager)
- [Restrictions on Non-SDK Interfaces](https://developer.android.com/guide/app-compatibility/restrictions-non-sdk-interfaces)
