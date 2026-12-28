| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-011 |
| **Title** | Work Manager Legacy 2 Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Work Manager Legacy 2 Demo Design Document

This document outlines the architecture, design, and implementation details for the **Work Manager Legacy 2 Demo** module (`com.adam.app.demoset.workmanager`) in DemoApp.

---

## 1. Overview
Demonstrates advanced WorkManager status monitoring and tag-based cancellation.

---

## 2. Requirements
- **FR-01**: Query work info by tag and observe live progress.

---

## 3. Design
```mermaid
graph TD
    UI["DemoWorkManagerMainAct"] --> LiveData["WorkInfo LiveData"]
```

```mermaid
classDiagram
    class DemoWorkManagerMainAct
    DemoWorkManagerMainAct --> LiveData
```

---

## 4. Implementation
- Uses `WorkManager.getWorkInfoByIdLiveData()`.

---

## 5. Verification
- Verify work status updates correctly in UI.

---

## 6. References
- [WorkManager States and Observation](https://developer.android.com/topic/libraries/architecture/workmanager/basics#states)
