| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-IPC-001 |
| **Title** | Share Provide Action Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Share Provide Action Demo Design Document

This document outlines the architecture, design, and implementation details for the **Share Provide Action Demo** module (`com.adam.app.demoset.shareprovider`) in DemoApp.

---

## 1. Overview
Demonstrates content sharing and action providers (`ShareActionProvider`) across apps.

---

## 2. Requirements
- **FR-01**: Share text and files using `Intent.ACTION_SEND` and ActionProviders.

---

## 3. Design
```mermaid
graph TD
    UI["DemoShareProvideAct"] --> Intent["Share Intent Builder"]
```

```mermaid
classDiagram
    class DemoShareProvideAct
    DemoShareProvideAct --> Intent
```

---

## 4. Implementation
- Uses `Intent`, `ShareCompat`.

---

## 5. Verification
- Verify share sheet opens with correct content.

---

## 6. References
- [Sharing Simple Data](https://developer.android.com/training/sharing/send)
