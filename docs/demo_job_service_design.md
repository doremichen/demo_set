| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-005 |
| **Title** | Job Service Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Job Service Demo Design Document

This document outlines the architecture, design, and implementation details for the **Job Service Demo** module (`com.adam.app.demoset.jobService`) in DemoApp.

---

## 1. Overview
Demonstrates deferred background background jobs using `JobScheduler` and `JobService`.

---

## 2. Requirements
- **FR-01**: Schedule jobs with network and charging constraints using `JobScheduler`.

---

## 3. Design
```mermaid
graph TD
    UI["DemoJobSvrAct"] --> VM["DemoJobSvrViewModel"]
    VM --> UseCase["ManageDataTransferUseCase"]
    UseCase --> JS["ModernDataTransferJobService"]
```

```mermaid
classDiagram
    class DemoJobSvrAct
    class DemoJobSvrViewModel
    class ManageDataTransferUseCase
    class ModernDataTransferJobService
    DemoJobSvrAct --> DemoJobSvrViewModel
    DemoJobSvrViewModel --> ManageDataTransferUseCase
    ManageDataTransferUseCase --> ModernDataTransferJobService
```

---

## 4. Implementation
- Uses `JobService` subclass and `JobInfo.Builder`.

---

## 5. Verification
- Verify job scheduling and execution under constraints.

---

## 6. References
- [JobScheduler Documentation](https://developer.android.com/reference/android/app/job/JobScheduler)
