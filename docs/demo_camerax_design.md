| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-005 |
| **Title** | CameraX Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# CameraX Demo Design Document

This document outlines the architecture, design, and implementation details for the **CameraX Demo** module (`com.adam.app.demoset.camera`) in DemoApp.

---

## 1. Overview
Demonstrates modern Android camera integration using Jetpack CameraX (`ProcessCameraProvider`, `Preview`, `ImageCapture`).

---

## 2. Requirements
- **FR-01**: Bind camera lifecycle to lifecycle owner and display preview/capture photo.

---

## 3. Design
```mermaid
graph TD
    UI["CameraXActivity"] --> VM["CameraXViewModel"]
    VM --> UC["CameraUseCase"]
    UC --> Repo["CameraRepositoryImpl"]
```

```mermaid
classDiagram
    class CameraXActivity
    class CameraXViewModel
    class CameraUseCase
    class CameraRepositoryImpl
    CameraXActivity --> CameraXViewModel
    CameraXViewModel --> CameraUseCase
    CameraUseCase --> CameraRepositoryImpl
```

---

## 4. Implementation
- Uses `ProcessCameraProvider`, `Preview`, `ImageCapture`.

---

## 5. Verification
- Verify preview and capture work successfully.

---

## 6. References
- [CameraX Overview](https://developer.android.com/media/camera/camerax)
