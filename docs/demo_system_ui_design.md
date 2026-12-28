| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-008 |
| **Title** | System UI Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# System UI Demo Design Document

This document outlines the architecture, design, and implementation details for the **System UI Demo** module (`com.adam.app.demoset.systemUI`) in DemoApp.

---

## 1. Overview
Demonstrates status bar, navigation bar, immersive mode, and window insets control.

---

## 2. Requirements
- **FR-01**: Hide/show system bars, change status bar color, and enable edge-to-edge immersive modes.

---

## 3. Design
```mermaid
graph TD
    UI["DemoSysUIAct"] --> Window["WindowInsetsControllerCompat"]
```

```mermaid
classDiagram
    class DemoSysUIAct
    DemoSysUIAct --> WindowInsetsControllerCompat
```

---

## 4. Implementation
- Uses `WindowInsetsControllerCompat` and `WindowCompat`.

---

## 5. Verification
- Verify system UI bar visibility toggles correctly.

---

## 6. References
- [Control system bars visibility](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
