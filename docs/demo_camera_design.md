| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-004 |
| **Title** | Camera 2 Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Camera 2 Demo Design Document

This document outlines the architecture, design, and implementation details for the **Camera 2 Demo** module (`com.adam.app.demoset.camera2`) in DemoApp.

---

## 1. Overview
Demonstrates low-level camera control using the `Camera2` API.

---

## 2. Requirements
- **FR-01**: Open camera device, create capture sessions, and render preview stream.

---

## 3. Design
```mermaid
graph TD
    UI["DemoCamera2Act2"] --> VM["Camera2ViewModel"]
    VM --> UC["CameraUseCase"]
    UC --> Repo["CameraRepositoryImpl"]
    Repo --> Ctrl["MyCameraController"]
```

```mermaid
classDiagram
    class DemoCamera2Act2
    class Camera2ViewModel
    class CameraUseCase
    class MyCameraController
    DemoCamera2Act2 --> Camera2ViewModel
    Camera2ViewModel --> CameraUseCase
    CameraUseCase --> MyCameraController
```

---

## 4. Implementation
- Uses `CameraDevice`, `CaptureRequest`, and `TextureView`.

---

## 5. Verification
- Verify camera preview renders properly on screen.

---

## 6. References
- [Camera2 API Guide](https://developer.android.com/media/camera/camera2)
