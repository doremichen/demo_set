| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-001 |
| **Title** | Device Admin Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Device Admin Demo Design Document

This document outlines the architecture, design, and implementation details for the **Device Admin Demo** module (`com.adam.app.demoset.lockscreen`) in DemoApp.

---

## 1. Overview
Demonstrates Android Device Administration API (`DeviceAdminReceiver`) for enforcing security policies and locking screen.

---

## 2. Requirements
- **FR-01**: Request device administrator privileges and lock device screen programmatically.

---

## 3. Design
```mermaid
graph TD
    UI["DemoDeviceAdminAct"] --> VM["DeviceAdminViewModel"]
    VM --> Receiver["MyAdminReceiver"]
```

```mermaid
classDiagram
    class DemoDeviceAdminAct
    class DeviceAdminViewModel
    class MyAdminReceiver
    DemoDeviceAdminAct --> DeviceAdminViewModel
    DeviceAdminViewModel --> MyAdminReceiver
```

---

## 4. Implementation
- Uses `DevicePolicyManager` and `DeviceAdminReceiver`.

---

## 5. Verification
- Verify device admin activation and remote screen lock.

---

## 6. References
- [Device Administration Overview](https://developer.android.com/guide/topics/admin/device-admin)
