| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-005 |
| **Title** | Privacy Capture Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Privacy Capture Demo Design Document

This document outlines the architecture, design, and implementation details for the **Privacy Capture Demo** module (`com.adam.app.demoset.privacy`) in DemoApp.

---

## 1. Overview
Demonstrates secure media capture and privacy-preserving screenshot/screen recording prevention (`FLAG_SECURE`).

---

## 2. Requirements
- **FR-01**: Prevent screen capture of sensitive UI screens using window flags.

---

## 3. Design
```mermaid
graph TD
    UI["PrivacyCaptureActivity"] --> Window["Window FLAG_SECURE"]
```

```mermaid
classDiagram
    class PrivacyCaptureActivity
    PrivacyCaptureActivity --> Window
```

---

## 4. Implementation
- Uses `getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, ...)`.

---

## 5. Verification
- Verify screenshots are blocked or rendered blank when secure flag is active.

---

## 6. References
- [Android Privacy Best Practices](https://developer.android.com/privacy)
