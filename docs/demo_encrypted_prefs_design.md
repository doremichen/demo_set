| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-003 |
| **Title** | Encrypted Shared Prefs Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Encrypted Shared Prefs Demo Design Document

This document outlines the architecture, design, and implementation details for the **Encrypted Shared Prefs Demo** module (`com.adam.app.demoset.encryption.sharedprefs`) in DemoApp. It saves the same value to a normal and an encrypted preference file, and shows both side by side.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how `EncryptedSharedPreferences` protects key-value data, compared with normal `SharedPreferences`.

### 1.2 Scope
- Save a key and value to both preference files.
- Load a key, and show the normal value, the decrypted value, and raw text from the encrypted file.
- Clear both files.
- Out of scope: encrypted databases (see [demo_encryption_database_design.md](demo_encryption_database_design.md)) and encrypted files.

### 1.3 Learning Objectives
- Create a master key in Android Keystore with `MasterKeys`.
- Read and write encrypted preferences with the normal `SharedPreferences` interface.
- See that both keys and values are encrypted in the XML file.

### 1.4 References
- [EncryptedSharedPreferences Reference](https://developer.android.com/reference/androidx/security/crypto/EncryptedSharedPreferences)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Save the entered key and value to both files.
- **FR-02**: Load the entered key from both files, and show both values.
- **FR-03**: Show raw text from the encrypted file, as an attacker would see it.
- **FR-04**: Clear all values in both files.
- **FR-05**: Show a message when the input is empty or an action is done.

### 2.2 Non-Functional Requirements
- **NFR-01**: Encrypt keys with AES256-SIV and values with AES256-GCM.
- **NFR-02**: Keep the master key in Android Keystore.
- **NFR-03**: Hide the keyboard after each action.

### 2.3 Use Cases
- **UC-01**: Save Pair (`onSaveClicked()`)
- **UC-02**: Load Key (`onLoadClicked()`)
- **UC-03**: Clear All (`onClearClicked()`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoEncryptedSharedPrefsAct` and `EncryptedPrefsViewModel`, connected by two-way Data Binding.
- **Data**: `EncryptedPrefsManager` opens and accesses the preference files.
- The ViewModel creates the manager directly. The module has no Domain layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoEncryptedSharedPrefsAct"] --> VM["EncryptedPrefsViewModel"]
    VM --> Mgr["EncryptedPrefsManager"]
    Mgr --> Normal["SharedPreferences: normal_demo_settings"]
    Mgr --> Enc["EncryptedSharedPreferences: encrypted_demo_settings"]
    Mgr -->|reads the same file without decryption| Raw["SharedPreferences: encrypted_demo_settings"]
    Enc --> KS["Android Keystore master key"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoEncryptedSharedPrefsAct {
        -EncryptedPrefsViewModel mViewModel
        -ActivityDemoEncryptedSharedPrefsBinding mBinding
        -onHideKeyboard(Boolean isHide)
    }
    class EncryptedPrefsViewModel {
        -EncryptedPrefsManager mManager
        +MutableLiveData mKeyInput
        +MutableLiveData mValueInput
        +MutableLiveData mNormalValue
        +MutableLiveData mDecryptedValue
        +MutableLiveData mRawEncryptedValue
        +MutableLiveData mLoadResultHeader
        +MutableLiveData mStatusMessage
        +isHideKeyboard() LiveData
        +ConsumeHideKeyboardEvent()
        +onSaveClicked()
        +onLoadClicked()
        +onClearClicked()
        -refreshValues(String key)
    }
    class EncryptedPrefsManager {
        -SharedPreferences mEncryptedPrefs
        -SharedPreferences mNormalPrefs
        -SharedPreferences mRawEncryptedPrefs
        +saveToEncrypted(String key, String value)
        +saveToNormal(String key, String value)
        +getFromEncrypted(String key) String
        +getFromNormal(String key) String
        +getRawEncryptedString(String key) String
        +clearAll()
    }

    DemoEncryptedSharedPrefsAct --> EncryptedPrefsViewModel : observes
    EncryptedPrefsViewModel --> EncryptedPrefsManager : saves and reads
```

### 3.4 Interaction Design
1. **Save**: The ViewModel checks the input, saves the pair to both files, and shows the saved values.
2. **Load**: The ViewModel reads the key from both files and shows the values.
3. **Clear**: The ViewModel clears both files and the shown values.
4. Each action sends an event to hide the keyboard, and the Activity marks it as handled.

### 3.5 State Design
- **Input state**: Key and value, connected by two-way binding.
- **Result state**: Header, normal value, decrypted value, raw text, and status message.

### 3.6 Data Design

| File | Keys | Values |
| :--- | :--- | :--- |
| `normal_demo_settings` | Plain text | Plain text |
| `encrypted_demo_settings` | Encrypted | Encrypted |

- The encrypted file also contains two entries for the library, which hold its encrypted key sets.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoEncryptedSharedPrefsAct`**: Connects the layout and hides the keyboard.
- **`EncryptedPrefsViewModel`**: Checks the input and holds the shown values.
- **`EncryptedPrefsManager`**: Opens the files, and opens the encrypted file a second time without decryption for the raw view.

### 4.2 Android APIs Used
- `androidx.security.crypto.EncryptedSharedPreferences` and `MasterKeys`
- `android.content.SharedPreferences`

### 4.3 Permissions & Configuration
- No permission is needed.
- The `androidx.security:security-crypto` library is added in `app/build.gradle`.

### 4.4 Lifecycle Management
- The ViewModel keeps the input and results after a configuration change.
- The saved values stay on the device until they are cleared or the app is uninstalled.

### 4.5 Error Handling
- If the encrypted file cannot be opened, the status shows the error.
- Empty input shows a message, and nothing is saved.

---

## 5. Verification

### 5.1 Test Scenarios
- Save a pair, then load it again after restarting the app.
- Save and load with empty input.
- Clear all, then load the key.
- Compare both XML files in a debug build.
- The module has no automated tests yet.

### 5.2 Expected Results
- The normal and decrypted values are the same as the input.
- The encrypted file contains neither the key nor the value as plain text.
- After clearing, both values are empty.

### 5.3 Known Limitations
- The raw view shows one entry of the encrypted file, which is not always the entry of the loaded key.
- `MasterKeys` and the `security-crypto` library are deprecated.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Android Keystore System](https://developer.android.com/privacy-and-security/keystore)
- [Security Library Releases](https://developer.android.com/jetpack/androidx/releases/security)
