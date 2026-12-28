| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-IPC-003 |
| **Title** | Binder Call Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Binder Call Demo Design Document

This document outlines the architecture, design, and implementation details for the **Binder Call Demo** module (`com.adam.app.demoset.binder`) in DemoApp.

---

## 1. Overview
Demonstrates AIDL and custom Binder IPC communication between client and remote service.

---

## 2. Requirements
- **FR-01**: Execute remote calls across process boundaries using AIDL interfaces.

---

## 3. Design
```mermaid
graph TD
    UI["DemoBinderAct"] --> VM["BinderViewModel"]
    VM --> Svc["MyAidlService / MyMessengerService"]
```

```mermaid
classDiagram
    class DemoBinderAct
    class BinderViewModel
    class MyAidlService
    DemoBinderAct --> BinderViewModel
    BinderViewModel --> MyAidlService
```

---

## 4. Implementation
- Uses `.aidl` definitions, `IBinder`, and `Messenger`.

---

## 5. Verification
- Verify successful cross-process method invocation and data return.

---

## 6. References
- [AIDL Guide](https://developer.android.com/guide/components/aidl)
