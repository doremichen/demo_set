| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-006 |
| **Title** | DataStore Kotlin Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# DataStore Kotlin Demo Design Document

This document outlines the architecture, design, and implementation details for the **DataStore Kotlin Demo** module (`com.adam.app.demoset.datastore.koltlin`) in DemoApp. The package name contains a typo (`koltlin`). The same screen exists as a [Java version](demo_datastore_design.md). Both share `SettingsModel`, but save their data in different files.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to save simple settings with Preferences DataStore in Kotlin, with coroutines and Flow.

### 1.2 Scope
- Save three settings: dark mode, language, and font size.
- Apply the dark mode and the language to the app directly after a change.
- Show the saved state and a log of all actions.
- Out of scope: Proto DataStore, and migration from `SharedPreferences`.

### 1.3 Learning Objectives
- Define typed keys for Preferences DataStore.
- Read the settings as a `Flow`, and convert it to `LiveData`.
- Write settings with the suspend function `edit()`.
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
    Repo --> Store["DataStore"]
    Store --> File["Preferences file"]
    Repo -->|Flow| VM
    VM -->|LiveData| UI
    UI -->|night mode| App["AppCompatDelegate"]
    UI -->|language| Locale["LocaleUtils"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DataStoreDemoAct {
        -SettingsViewModel _viewModel
        -LogAdapter _logAdapter
        -String _currentLanguage
        -setupListeners()
        -observeData()
        -updateUI(SettingsModel settings)
        -updateLog(List it)
    }
    class SettingsViewModel {
        -SettingsRepository _repository
        -MutableLiveData _logs
        +LiveData settings
        +LiveData logs
        +toggleDarkMode(boolean isDarkMode)
        +changeLanguage(String language)
        +setFontSize(float fontSize)
        +getSettingsSummary(SettingsModel settings) String
        +addLog(String log)
    }
    class SettingsRepository {
        -DataStore dataStore
        +Flow settingsFlow
        +getInstance(Context context)$ SettingsRepository
        +setDarkMode(boolean isDarkMode)
        +setLanguage(String language)
        +setFontSize(float fontSize)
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
- `settings` is created with `asLiveData()`, so the file is observed only while the screen is active, plus a short timeout.
- `_currentLanguage` prevents a second change to the same language, but only inside one Activity instance.

### 3.6 Data Design
- **File**: Preferences DataStore `settings`.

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
- `preferencesDataStore`, `DataStore.data`, and `edit()`
- Kotlin `Flow` with `catch` and `map`, `asLiveData()`, and `viewModelScope`
- `AppCompatDelegate.setDefaultNightMode()` and `setApplicationLocales()`
- Material `Slider`, `MaterialSwitch`, and `MaterialButtonToggleGroup`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.
- The night mode and the language are changed for the whole app, not only for this screen.

### 4.4 Lifecycle Handling
- A change of the night mode or the language recreates the Activity. The ViewModel keeps the log.
- Write operations run in `viewModelScope`, so they are canceled when the ViewModel is cleared.

### 4.5 Error Handling
- An `IOException` while reading is replaced with empty preferences, so the default values are used. Other exceptions are thrown again.
- Write errors are not handled.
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
- On API 24-32, choosing English recreates the screen again and again, because each new Activity starts with `zh_TW` as its current language.
- `zh_TW` is not a valid language tag (`zh-TW` is), so the Chinese button does not select Chinese on API 33 and later.
- The language buttons do not show the saved language.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Kotlin Flow](https://developer.android.com/kotlin/flow)
- Related demo: [demo_datastore_design.md](demo_datastore_design.md)
