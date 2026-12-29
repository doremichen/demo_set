| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-005 |
| **Title** | DataStore Java Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# DataStore Java Demo Design Document

This document outlines the architecture, design, and implementation details for the **DataStore Java Demo** module (`com.adam.app.demoset.datastore.java`) in DemoApp. The same screen exists as a [Kotlin version](demo_datastore_koltlin_design.md). Both share `SettingsModel`, but save their data in different files.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to save simple settings with Preferences DataStore in Java, with RxJava.

### 1.2 Scope
- Save three settings: dark mode, language, and font size.
- Apply the dark mode and the language to the app directly after a change.
- Show the saved state and a log of all actions.
- Out of scope: Proto DataStore, and migration from `SharedPreferences`.

### 1.3 Learning Objectives
- Define typed keys for Preferences DataStore.
- Read the settings as a `Flowable`, and publish them with `LiveData`.
- Write settings with `updateDataAsync()`, and release the subscriptions.
- Change the night mode and the app language at runtime.

### 1.4 References
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [Per-App Language Preferences](https://developer.android.com/guide/topics/resources/app-languages)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Load the saved settings when the screen opens.
- **FR-02**: Turn dark mode on or off with a switch.
- **FR-03**: Choose Chinese or English with two buttons.
- **FR-04**: Choose the font size with a slider (0.8 to 1.5), and save it when the slider is released.
- **FR-05**: Show a summary of the saved settings. The font size changes the size of the summary title.
- **FR-06**: Log each action and scroll to the newest entry.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not read or write the file on the main thread.
- **NFR-02**: Use only one DataStore instance for the file.
- **NFR-03**: Use default values if the file cannot be read.

### 2.3 Use Cases
- **UC-01**: Load Settings (`SettingsViewModel`)
- **UC-02**: Change Dark Mode (`SettingsViewModel`)
- **UC-03**: Change Language (`SettingsViewModel`)
- **UC-04**: Change Font Size (`SettingsViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DataStoreDemoAct`, `SettingsViewModel`, and the shared `LogAdapter`.
- **Data**: `SettingsRepository` (singleton) wraps the DataStore.
- **Model**: `SettingsModel` is an immutable class with the three settings.
- The Activity applies the settings to the app. The shared class `LocaleUtils` changes the language.
- The demo does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DataStoreDemoAct"] --> VM["SettingsViewModel"]
    VM --> Repo["SettingsRepository"]
    Repo --> Store["RxDataStore"]
    Store --> File["Preferences file"]
    Repo -->|Flowable| VM
    VM -->|LiveData| UI
    UI -->|night mode| App["AppCompatDelegate"]
    UI -->|language| Locale["LocaleUtils"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DataStoreDemoAct {
        -SettingsViewModel mViewModel
        -LogAdapter mLogAdapter
        -String mCurrentLanguage
        -observerData()
        -updateSettings(SettingsModel settings)
        -updateLog(List strings)
    }
    class SettingsViewModel {
        -SettingsRepository mRepository
        -CompositeDisposable mDisposables
        -MutableLiveData mSettings
        -MutableLiveData mLogs
        +getSettings() LiveData
        +getLog() LiveData
        +toggleDarkMode(boolean isDarkMode)
        +changeLanguage(String language)
        +setFontSize(float fontSize)
        +getFormattedSummary(SettingsModel settings) String
        +addLog(String msg)
    }
    class SettingsRepository {
        -RxDataStore mDataStore
        +getInstance(Context ctx)$ SettingsRepository
        +getSettings() Flowable
        +setDarkMode(boolean isDarkMode) Single
        +setLanguage(String language) Single
        +setFontSize(float fontSize) Single
    }
    class SettingsModel {
        -boolean mDarkMode
        -String mLanguage
        -float mFontSize
    }
    DataStoreDemoAct --> SettingsViewModel : observes
    SettingsViewModel --> SettingsRepository : reads and writes
    SettingsRepository ..> SettingsModel : creates
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DataStoreDemoAct
    participant VM as SettingsViewModel
    participant Repo as SettingsRepository
    User->>UI: change the dark mode switch
    UI->>VM: toggleDarkMode(true)
    VM->>Repo: setDarkMode(true)
    Repo->>Repo: write the file in the background
    Repo-->>VM: new SettingsModel
    VM->>UI: settings LiveData
    UI->>UI: apply the night mode, update the summary
```

### 3.5 State Management
- DataStore is the source of truth. The screen changes only when the new value comes back from the file.
- The ViewModel subscribes to the settings in its constructor, and copies each value to `LiveData`.
- `mCurrentLanguage` is never changed, so it does not hold the current language.

### 3.6 Data Design
- **File**: Preferences DataStore `user_settings`.

| Key | Type | Default |
| :--- | :--- | :--- |
| `is_dark_mode` | boolean | `true` |
| `language` | string (`zh_TW` or `en`) | `zh_TW` |
| `font_size` | float | `1.0` |

- The log is kept only in memory.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DataStoreDemoAct`**: Applies the settings, and handles the slider.
- **`SettingsViewModel`**: Starts the write operations, creates the texts, and keeps the log.
- **`SettingsRepository`**: Defines the keys, and converts the preferences to a `SettingsModel`.
- **`LocaleUtils`**: Uses the per-app language API on API 33+, and recreates the Activity on older versions.

### 4.2 Android APIs Used
- `RxPreferenceDataStoreBuilder`, `RxDataStore`, and `updateDataAsync()`
- RxJava 3 `Flowable`, `Single`, and `CompositeDisposable`
- `AppCompatDelegate.setDefaultNightMode()` and `setApplicationLocales()`
- Material `Slider`, `MaterialSwitch`, and `MaterialButtonToggleGroup`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.
- The night mode and the language are changed for the whole app, not only for this screen.

### 4.4 Lifecycle Handling
- A change of the night mode or the language recreates the Activity. The ViewModel keeps the log.
- `onCleared()` releases all subscriptions.

### 4.5 Error Handling
- A read error is replaced with the default settings. The stream then ends, so later changes are not shown.
- Write errors are added to the log.
- The font size is limited to the range of the slider.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on API 33 or later:
1. Open the screen for the first time.
2. Turn dark mode off.
3. Change the font size.
4. Tap English.
5. Close the app and open the screen again.

### 5.2 Expected Results
1. The default settings are shown, and the app changes to dark mode.
2. The app changes to light mode, and the summary is updated.
3. The size of the summary title changes when the slider is released.
4. The texts change to English.
5. All settings are still the same.

### 5.3 Known Limitations
- On API 24-32, the default language `zh_TW` recreates the screen again and again, because it never matches the language code of the current locale.
- `zh_TW` is not a valid language tag (`zh-TW` is), so the Chinese button does not select Chinese on API 33 and later.
- The English button is always shown as selected.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [RxJava](https://github.com/ReactiveX/RxJava)
- Related demo: [demo_datastore_koltlin_design.md](demo_datastore_koltlin_design.md)
