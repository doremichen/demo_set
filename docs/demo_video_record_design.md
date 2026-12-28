| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-006 |
| **Title** | Video Record Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Video Record Demo Design Document

This document outlines the architecture, design, and implementation details for the **Video Record Demo** module (`com.adam.app.demoset.video`) in DemoApp.

---

## 1. Overview
Demonstrates video recording using MediaRecorder and Camera2/CameraX.

---

## 2. Requirements
- **FR-01**: Record video to file storage with audio and video tracks.

---

## 3. Design
```mermaid
graph TD
    UI["DemoVideoRecordAct"] --> Mgr["VideoRecordManager"]
    Mgr --> MR["MediaRecorder"]
```

```mermaid
classDiagram
    class DemoVideoRecordAct
    class VideoRecordManager
    DemoVideoRecordAct --> VideoRecordManager
```

---

## 4. Implementation
- Uses `MediaRecorder` and `CamcorderProfile`.

---

## 5. Verification
- Verify video recording saves valid output file.

---

## 6. References
- [MediaRecorder Documentation](https://developer.android.com/reference/android/media/MediaRecorder)
