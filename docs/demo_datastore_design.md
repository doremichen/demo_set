| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-STO-005 |
| **Title** | DataStore Java Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# DataStore Java Demo Design Document

This document outlines the architecture, design, and implementation details for the **DataStore Java Demo** module (`com.adam.app.demoset.datastore.java`) in DemoApp.

---

## 1. Overview
Demonstrates Preferences DataStore usage in Java for storing key-value pairs reactively.

---

## 2. Requirements
- **FR-01**: Read and write preferences storage asynchronously using DataStore.

---

## 3. Design
```mermaid
graph TD
    UI["DataStoreDemoAct"] --> VM["SettingsViewModel"]
    VM --> Repo["SettingsRepository"]
```

```mermaid
classDiagram
    class DataStoreDemoAct
    class SettingsViewModel
    class SettingsRepository
    DataStoreDemoAct --> SettingsViewModel
    SettingsViewModel --> SettingsRepository
```

---

## 4. Implementation
- Uses Preferences DataStore and RxJava/Futures or Coroutines interoperability.

---

## 5. Verification
- Verify preference persistence across app restarts.

---

## 6. References
- [Preferences DataStore Guide](https://developer.android.com/topic/libraries/architecture/datastore)
