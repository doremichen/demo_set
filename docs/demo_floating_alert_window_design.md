| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-UI-003 |
| **Title** | Floating Alert Window Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Floating Alert Window Demo Design Document

This document outlines the architecture, design, and implementation details for the **Floating Alert Window Demo** module (`com.adam.app.demoset.floatingwindow`) in DemoApp.

---

## 1. Overview
Demonstrates persistent floating overlay widgets (`TYPE_APPLICATION_OVERLAY`).

---

## 2. Requirements
- **FR-01**: Render draggable floating view over other apps.

---

## 3. Design
```mermaid
graph TD
    UI["DemoFloatingWindowAct"] --> Svr["FloatingWindowSvr"]
    Svr --> View["CircleView"]
```

```mermaid
classDiagram
    class DemoFloatingWindowAct
    class FloatingWindowSvr
    class CircleView
    DemoFloatingWindowAct --> FloatingWindowSvr
    FloatingWindowSvr --> CircleView
```

---

## 4. Implementation
- `WindowManager` layout params with touch listeners for dragging.

---

## 5. Verification
- Verify drag movement and permission checks (`ACTION_MANAGE_OVERLAY_PERMISSION`).

---

## 6. References
- [Overlay Permission Guide](https://developer.android.com/reference/android/provider/Settings#ACTION_MANAGE_OVERLAY_PERMISSION)
