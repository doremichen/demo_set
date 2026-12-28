| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-012 |
| **Title** | Quick Setting Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Quick Setting Demo Design Document

This document outlines the architecture, design, and implementation details for the **Quick Setting Demo** module (`com.adam.app.demoset.quicksetting`) in DemoApp.

---

## 1. Overview
Demonstrates custom Quick Settings tiles (`TileService`) in the notification shade.

---

## 2. Requirements
- **FR-01**: Implement custom `TileService` that updates state in the quick settings panel.

---

## 3. Design
```mermaid
graph TD
    UI["QuickSettingActivity"] --> TS["TileService"]
```

```mermaid
classDiagram
    class QuickSettingActivity
    class TileService
    QuickSettingActivity --> TileService
```

---

## 4. Implementation
- Uses `TileService` subclass registered in AndroidManifest.

---

## 5. Verification
- Verify tile appears in Quick Settings and toggles state.

---

## 6. References
- [Quick Settings Tiles Guide](https://developer.android.com/develop/ui/views/appwidgets/quick-settings-tiles)
