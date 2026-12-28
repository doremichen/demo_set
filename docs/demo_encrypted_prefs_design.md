| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-003 |
| **Title** | Encrypted Shared Prefs Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Encrypted Shared Prefs Demo Design Document

This document outlines the architecture, design, and implementation details for the **Encrypted Shared Prefs Demo** module (`com.adam.app.demoset.encryption.sharedprefs`) in DemoApp.

---

## 1. Overview
Demonstrates secure key-value storage using Jetpack Security `EncryptedSharedPreferences`.

---

## 2. Requirements
- **FR-01**: Encrypt shared preference keys and values using MasterKeys and Android Keystore.

---

## 3. Design
```mermaid
graph TD
    UI["DemoEncryptedSharedPrefsAct"] --> VM["EncryptedPrefsViewModel"]
    VM --> Mgr["EncryptedPrefsManager"]
```

```mermaid
classDiagram
    class DemoEncryptedSharedPrefsAct
    class EncryptedPrefsViewModel
    class EncryptedPrefsManager
    DemoEncryptedSharedPrefsAct --> EncryptedPrefsViewModel
    EncryptedPrefsViewModel --> EncryptedPrefsManager
```

---

## 4. Implementation
- Uses `EncryptedSharedPreferences` and `MasterKey`.

---

## 5. Verification
- Verify secure read/write of encrypted preference items.

---

## 6. References
- [Encrypt files and shared preferences](https://developer.android.com/topic/security/data)
