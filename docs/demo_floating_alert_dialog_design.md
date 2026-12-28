| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-UI-002 |
| **Title** | Floating Alert Dialog Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Floating Alert Dialog Demo Design Document

This document outlines the architecture, design, and implementation details for the **Floating Alert Dialog Demo** module (`com.adam.app.demoset.floatingDlg`) in DemoApp.

---

## 1. Overview
Demonstrates overlay dialogs and system alert windows.

---

## 2. Requirements
- **FR-01**: Display floating dialogs above application windows.

---

## 3. Design
```mermaid
graph TD
    UI["DemoFloatingDialogAct"] --> Svr["FloatingDialogSvr"]
```

```mermaid
classDiagram
    class DemoFloatingDialogAct
    class FloatingDialogSvr
    DemoFloatingDialogAct --> FloatingDialogSvr
```

---

## 4. Implementation
- Uses `WindowManager` with `TYPE_APPLICATION_OVERLAY`.

---

## 5. Verification
- Verify floating dialog appears and responds to touch events.

---

## 6. References
- [Window Manager Guide](https://developer.android.com/reference/android/view/WindowManager)
