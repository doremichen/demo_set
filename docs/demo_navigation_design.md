| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-010 |
| **Title** | Navigation Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Navigation Demo Design Document

This document outlines the architecture, design, and implementation details for the **Navigation Demo** module (`com.adam.app.demoset.navigation`) in DemoApp. A PlantUML class diagram is also available in the source folder: [navigation_class_design.puml](../app/src/main/java/com/adam/app/demoset/navigation/navigation_class_design.puml).

---

## 1. Overview

### 1.1 Purpose
Demonstrates the Navigation component with one Activity, two Fragments, and a bottom navigation bar. The settings page also stores a value with DataStore.

### 1.2 Scope
- Switch between a home page and a settings page.
- Update the title bar and the bottom bar automatically.
- Save one setting, and clear it again.
- Out of scope: passing arguments, actions between destinations, deep links, and nested graphs.

### 1.3 Learning Objectives
- Define destinations in a navigation graph.
- Connect `NavController` with the bottom bar and the action bar.
- Give each Fragment its own ViewModel.
- Read a DataStore value as `LiveData` through RxJava.

### 1.4 References
- [Navigation Component](https://developer.android.com/guide/navigation)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the home page first.
- **FR-02**: Change the page with the bottom navigation bar.
- **FR-03**: Show the label of the current page in the title bar.
- **FR-04**: Show the current time on the home page when the refresh button is tapped.
- **FR-05**: Save the notification switch on the settings page, and show it again later.
- **FR-06**: Reset the saved setting with a button.
- **FR-07**: Return to the home page with the button on the settings page, the back key, or the Up arrow.

### 2.2 Non-Functional Requirements
- **NFR-01**: Read and write the setting outside the main thread.
- **NFR-02**: Release the binding of a Fragment in `onDestroyView()`.
- **NFR-03**: Keep only one DataStore instance for the file.

### 2.3 Use Cases
- **UC-01**: Navigate Between Pages (`DemoNavigationAct`)
- **UC-02**: Refresh Home Text (`HomeViewModel`)
- **UC-03**: Change or Clear Setting (`SettingViewModel`, `SettingRepository`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoNavigationAct` hosts the pages. `HomeFragment` and `SettingFragment` have their own ViewModels.
- **Data**: `SettingRepository` (singleton) wraps the DataStore.
- `NavigationUI` finds the page for a menu item because both have the same ID.
- The demo does not use Hilt. `SettingViewModel` gets the Repository with `getInstance()`.

### 3.2 Architecture
```mermaid
graph TD
    Act["DemoNavigationAct"] --> Nav["NavController"]
    Bar["BottomNavigationView"] --> Nav
    Nav --> Graph["nav_graph.xml"]
    Graph --> Home["HomeFragment"]
    Graph --> Setting["SettingFragment"]
    Home --> HomeVM["HomeViewModel"]
    Setting --> SettingVM["SettingViewModel"]
    SettingVM --> Repo["SettingRepository"]
    Repo --> Store["RxDataStore"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoNavigationAct {
        -ActivityDemoNavigationBinding mBinding
        -NavController mNavController
        -AppBarConfiguration mAppBarConfiguration
        +onSupportNavigateUp() boolean
    }
    class DemoNavigationViewModel
    class HomeFragment {
        -HomeViewModel mViewModel
        -FragmentHomeBinding mBinding
    }
    class HomeViewModel {
        -MutableLiveData mText
        -Context mContext
        +getText() LiveData
        +onRefreshClick()
    }
    class SettingFragment {
        -SettingViewModel mViewModel
        -FragmentSettingBinding mBinding
        -onBack(View view)
    }
    class SettingViewModel {
        -SettingRepository mRepository
        -LiveData mNotificationEnabled
        +getNotificationEnabled() LiveData
        +onNotificationChanged(boolean enabled)
        +clearSettings()
    }
    class SettingRepository {
        -SettingRepository sInstance$
        -RxDataStore mDataStore
        +getInstance(Context context)$ SettingRepository
        +getNotificationEnabled() Flowable
        +setNotificationEnabled(Boolean enabled)
        +clearAllSettings()
    }
    DemoNavigationAct --> DemoNavigationViewModel : creates and binds
    DemoNavigationAct ..> HomeFragment : shows by NavController
    DemoNavigationAct ..> SettingFragment : shows by NavController
    HomeFragment --> HomeViewModel : creates and binds
    SettingFragment --> SettingViewModel : creates and binds
    SettingViewModel --> SettingRepository : reads and writes
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant Nav as NavController
    participant UI as SettingFragment
    participant VM as SettingViewModel
    participant Repo as SettingRepository
    User->>Nav: tap Settings in the bottom bar
    Nav->>UI: show the page
    UI->>VM: observe notificationEnabled
    VM->>Repo: getNotificationEnabled()
    Repo-->>UI: saved value
    User->>UI: change the switch
    UI->>VM: onNotificationChanged()
    VM->>Repo: setNotificationEnabled()
    Repo-->>UI: new value from DataStore
    User->>UI: tap return
    UI->>Nav: popBackStack()
```

### 3.5 State Management
- `NavController` holds the current page and the back stack.
- DataStore is the source of truth for the setting. The switch shows the value that comes back from it.
- `onNotificationChanged()` ignores a value that is equal to the current one. This stops a loop, because setting the switch from code also calls the listener.
- The text of the home page is kept in `HomeViewModel`.

### 3.6 Data Design
- **File**: Preferences DataStore `navigation_settings`.
- **Key**: `notification_enabled` (boolean). The default is false.
- The setting is only an example. It does not change any notification or permission.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoNavigationAct`**: Finds the `NavHostFragment` and connects the bars.
- **`nav_graph.xml`**: Defines two destinations, `homeFragment` (start) and `settingFragment`. It has no actions or arguments.
- **`HomeFragment`** and **`SettingFragment`**: Show the pages with Data Binding.
- **`SettingRepository`**: Reads the setting as a `Flowable`, and writes it with `updateDataAsync()`.
- **`DemoNavigationViewModel`**: Empty class. It is only a placeholder.

### 4.2 Android APIs Used
- `NavHostFragment`, `NavController`, `NavigationUI`, and `AppBarConfiguration`
- `BottomNavigationView`
- `RxDataStore` and `LiveDataReactiveStreams`
- `AndroidViewModel` and Data Binding

### 4.3 Permissions & Configuration
- No permissions are needed.
- The title bar is the action bar of the app theme `Theme.DemoSet`.
- The Activity is not exported.

### 4.4 Lifecycle Handling
- Both Fragments set their binding to null in `onDestroyView()`, and use the Fragment as lifecycle owner.
- The DataStore is read only while `notificationEnabled` has an active observer.

### 4.5 Error Handling
- A missing key returns false.
- If the `NavHostFragment` is not found, `onCreate()` stops without connecting the bars.
- Read and write errors of the DataStore are not handled.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen, and tap refresh.
2. Tap Settings in the bottom bar.
3. Turn the switch on, close the demo, and open the settings page again.
4. Tap reset.
5. Return with the button, the back key, and the Up arrow.

### 5.2 Expected Results
1. The home page is shown, and its text shows the current time.
2. The settings page is shown, and the title changes.
3. The switch is still on.
4. The switch turns off.
5. The home page is shown each time, and the bottom bar follows.

### 5.3 Known Limitations
- The settings page is a main page of the bottom bar, but it still shows an Up arrow.
- The switch label mentions the notification permission, but only a value is saved.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Connect UI Components to NavController](https://developer.android.com/guide/navigation/integrations/ui)
- [LiveDataReactiveStreams](https://developer.android.com/reference/androidx/lifecycle/LiveDataReactiveStreams)
