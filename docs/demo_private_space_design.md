| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-006 |
| **Title** | Private Space Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Private Space Demo Design Document

This document outlines the architecture, design, and implementation details for the **Private Space Demo** module (`com.adam.app.demoset.privatespace`) in DemoApp.

---

## 1. Overview
Demonstrates Android 15 Private Space integration for isolating sensitive apps and data.

---

## 2. Requirements
- **FR-01**: Manage and interact with private space user profiles and launcher intents.

---

## 3. Design
```mermaid
graph TD
    UI["PrivateSpaceActivity"] --> API["LauncherApps / UserManager"]
```

```mermaid
classDiagram
    class PrivateSpaceActivity
    PrivateSpaceActivity --> API
```

---

## 4. Implementation
- Uses `LauncherApps` and profile management APIs.

---

## 5. Verification
- Verify private space availability and intent launching.

---

## 6. References
- [Android Private Space Documentation](https://developer.android.com/about/versions/15/features/private-space)
