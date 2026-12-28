| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-003 |
| **Title** | Flash Light Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Flash Light Demo Design Document

This document outlines the architecture, design, and implementation details for the **Flash Light Demo** module (`com.adam.app.demoset.flashlight`) in DemoApp.

---

## 1. Overview
Demonstrates camera torch control using `CameraManager`.

---

## 2. Requirements
- **FR-01**: Toggle flashlight torch on and off.

---

## 3. Design
```mermaid
graph TD
    UI["FlashLightWelcomeAct"] --> VM["ModernViewModel"]
    VM --> UC["FlashLightUseCase"]
    UC --> Svc["FlashLightService"]
```

```mermaid
classDiagram
    class FlashLightWelcomeAct
    class ModernViewModel
    class FlashLightUseCase
    class FlashLightService
    FlashLightWelcomeAct --> ModernViewModel
    ModernViewModel --> FlashLightUseCase
    FlashLightUseCase --> FlashLightService
```

---

## 4. Implementation
- Uses `CameraManager.setTorchMode()`.

---

## 5. Verification
- Verify flash light turns on and off correctly.

---

## 6. References
- [CameraManager Documentation](https://developer.android.com/reference/android/hardware/camera2/CameraManager)
