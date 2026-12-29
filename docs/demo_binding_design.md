| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-006 |
| **Title** | Data Binding Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Data Binding Demo Design Document

This document outlines the architecture, design, and implementation details for the **Data Binding Demo** module (`com.adam.app.demoset.databinding`) in DemoApp. The first screen shows View Binding, and the second screen shows Data Binding.

---

## 1. Overview

### 1.1 Purpose
Demonstrates the difference between View Binding and Data Binding with two small screens.

### 1.2 Scope
- **View Binding**: Read and check a name field without `findViewById()`.
- **Data Binding**: Connect a text field to a ViewModel in both directions, and update a welcome text while the user types.
- Out of scope: Binding Adapters, observable fields, and saving the name.

### 1.3 Learning Objectives
- Access views with a generated binding class.
- Use two-way binding (`@={}`) with `MutableLiveData`.
- Set a lifecycle owner, so the layout can observe `LiveData`.
- Know when View Binding is enough and when Data Binding helps.

### 1.4 References
- [View Binding](https://developer.android.com/topic/libraries/view-binding)
- [Two-Way Data Binding](https://developer.android.com/topic/libraries/data-binding/two-way)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Let the user enter a name on the first screen.
- **FR-02**: Show an error on the field if the name is empty when the next button is tapped.
- **FR-03**: Otherwise, hide the keyboard, clear the field, and open the welcome screen.
- **FR-04**: Update the welcome text on the second screen while the user types.
- **FR-05**: Close each screen with its exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not use `findViewById()`.
- **NFR-02**: Keep the entered name on the welcome screen across configuration changes.

### 2.3 Use Cases
- **UC-01**: Check Name (`DemoBindingAct`)
- **UC-02**: Update Welcome Text (`WelcomeBindingAct`, `WelcomeViewModel`)

---

## 3. Design

### 3.1 Design Overview
- `DemoBindingAct` uses View Binding only. It has no ViewModel, and its layout has no `<layout>` tag.
- `WelcomeBindingAct` uses Data Binding with `WelcomeViewModel`.
- The two screens do not share data. The name from the first screen is only checked and is not passed on.
- There is no Domain or Data layer.

### 3.2 Architecture
```mermaid
graph TD
    First["DemoBindingAct"] -->|View Binding| L1["activity_demo_binding.xml"]
    First -->|startActivity, no extras| Second["WelcomeBindingAct"]
    Second --> VM["WelcomeViewModel"]
    L2["activity_welcome_binding.xml"] <-->|two-way binding| VM
    VM -->|userName observer| Second
    Second -->|set welcome text| L2
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoBindingAct {
        -ActivityDemoBindingBinding mBinding
        #onCreate(Bundle savedInstanceState)
    }
    class WelcomeBindingAct {
        -ActivityWelcomeBindingBinding mBinding
        -WelcomeViewModel mViewModel
        #onCreate(Bundle savedInstanceState)
    }
    class WelcomeViewModel {
        +MutableLiveData userName
        +MutableLiveData welcomeMessage
    }
    DemoBindingAct ..> WelcomeBindingAct : opens
    WelcomeBindingAct --> WelcomeViewModel : creates and binds
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant First as DemoBindingAct
    participant Second as WelcomeBindingAct
    participant VM as WelcomeViewModel
    User->>First: tap next
    alt name is empty
        First->>User: error on the field
    else name is entered
        First->>Second: startActivity()
        User->>Second: type a name
        Second->>VM: two-way binding sets userName
        VM->>Second: userName observer
        Second->>User: set the welcome text
        Second->>VM: two-way binding sets welcomeMessage
    end
```

### 3.5 State Management
- `userName` holds the text of the input field, and `welcomeMessage` holds the shown text. Both are in `WelcomeViewModel`.
- Both start without a value, so the welcome text is empty until the user types.
- The Activity creates the welcome text, because it needs the string resource. The two-way binding then writes it back to `welcomeMessage`.

### 3.6 Data Design
- No data is saved or passed between the screens.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoBindingAct`**: First screen. Checks the name and opens the second screen.
- **`WelcomeBindingAct`**: Second screen. Connects the layout and the ViewModel, and observes `userName`.
- **`WelcomeViewModel`**: Holds the two values.

### 4.2 Android APIs Used
- View Binding and Data Binding generated classes
- `ViewModel` and `MutableLiveData`
- `TextInputLayout` and `TextInputEditText`

### 4.3 Permissions & Configuration
- No permissions are needed.
- `viewBinding` and `dataBinding` are enabled in `app/build.gradle`.
- A layout with a `<layout>` tag gets a Data Binding class. Other layouts get a View Binding class.
- Both activities have no `label`, so the title bar shows the app name.

### 4.4 Lifecycle Handling
- `setLifecycleOwner()` connects the binding to the Activity. Without it, `LiveData` changes do not reach the layout.
- `WelcomeViewModel` keeps the name across configuration changes.

### 4.5 Error Handling
- An empty name shows an error on the field, and the second screen is not opened.
- A name with only spaces is accepted.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Tap next with an empty field.
2. Enter a name and tap next.
3. Type a name on the welcome screen.
4. Change the system theme on the welcome screen.
5. Go back to the first screen.

### 5.2 Expected Results
1. An error is shown on the field.
2. The welcome screen opens with an empty field.
3. The welcome text changes with each letter.
4. The name and the welcome text are kept.
5. The name field is empty.

### 5.3 Known Limitations
- The user must enter a name twice, because the first screen does not pass it on.
- The welcome text uses two-way binding, although a `TextView` needs only one-way binding.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Data Binding Library](https://developer.android.com/topic/libraries/data-binding)
- [Use LiveData with Data Binding](https://developer.android.com/topic/libraries/data-binding/architecture)
