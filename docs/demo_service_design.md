| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-004 |
| **Title** | Demo Service Design Document |
| **Category** | System |
| **Status** | Approved |

# Demo Service Design Document

This document outlines the architecture, design, and implementation details for the **Demo Service** module (`com.adam.app.demoset.demoService`) in DemoApp. It demonstrates local services, bound services, foreground services, and IPC communication.

---

## 1. Overview

### 1.1 Purpose
Demonstrates Android Service lifecycle management, bound services, and inter-component communication.

### 1.2 Scope
- Local Service vs Remote Service (`AIDL` / Messenger).
- Foreground service notifications.
- ViewModel integration with service binders.

### 1.3 Learning Objectives
- Master Android Service lifecycles (`onStartCommand`, `onBind`, `onDestroy`).

### 1.4 References
- [Android Services Overview](https://developer.android.com/guide/components/services)

---

## 2. Requirements
- **FR-01**: Start, stop, bind, and unbind local and remote services.
- **FR-02**: Observe service status and log output in UI.

---

## 3. Design

### 3.1 Architecture
```mermaid
graph TD
    UI["DemoServiceActivity"] --> VM["ServiceMonitorViewModel"]
    VM --> Helper["ServiceHelper"]
    Helper --> Svr["LocalService / RemoteService"]
```

### 3.2 Class Design
```mermaid
classDiagram
    class DemoServiceActivity
    class ServiceMonitorViewModel
    class LocalService
    class RemoteService
    DemoServiceActivity --> ServiceMonitorViewModel
    ServiceMonitorViewModel --> LocalService
    ServiceMonitorViewModel --> RemoteService
```

---

## 4. Implementation
- Uses standard Android `Service`, `ServiceConnection`, and `Messenger`.

---

## 5. Verification
- Verify starting and binding services logs correct lifecycle events.

---

## 6. References
- [Services Guide](https://developer.android.com/guide/components/services)
