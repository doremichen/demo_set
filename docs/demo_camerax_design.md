| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-005 |
| **Title** | CameraX Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# CameraX Demo Design Document

This document outlines the architecture, design, and implementation details for the **CameraX Demo** module (`com.adam.app.demoset.camera`) in DemoApp. It shows a preview and takes photos with Jetpack CameraX, and can be compared with the Camera2 demo in [demo_camera_design.md](demo_camera_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates how CameraX shows a preview and takes photos with little code, because it follows the lifecycle of the screen.

### 1.2 Scope
- Show a preview from the rear or front camera.
- Take a photo and save it to the shared picture folder.
- Open the last photo in another app.
- Out of scope: video capture and image analysis.

### 1.3 Learning Objectives
- Bind `Preview` and `ImageCapture` to a lifecycle with `ProcessCameraProvider`.
- Save a photo with `MediaStore`.
- Change the camera by changing state in the ViewModel.
- Use one enum as a set of use cases (`RULE-PAT-01`).

### 1.4 References
- [CameraX Overview](https://developer.android.com/media/camera/camerax)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Ask for the camera permission, and close the screen if it is denied.
- **FR-02**: Show the preview, and the selected camera in the status text.
- **FR-03**: Switch between the rear and front cameras.
- **FR-04**: Take a photo, save it, and show the result in the status text.
- **FR-05**: Open the last photo in another app.

### 2.2 Non-Functional Requirements
- **NFR-01**: Let CameraX open and close the camera with the lifecycle of the screen.
- **NFR-02**: Keep the selected camera after a configuration change.
- **NFR-03**: Inject the dependencies with Hilt.

### 2.3 Use Cases
- **UC-01**: Start Camera (`START_CAMERA`)
- **UC-02**: Capture Photo (`CAPTURE_PHOTO`)
- **UC-03**: Observe Status and Last Photo (`GET_STATUS`, `GET_LAST_PHOTO`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `CameraXActivity` and `CameraXViewModel`, connected by Data Binding.
- **Domain**: The `CameraUseCase` enum, `CameraUseCaseDispatcher`, `CameraBridge`, and the `CameraRepository` interface.
- **Data**: `CameraRepositoryImpl` uses CameraX and `MediaStore`.
- The dispatcher gives the enum access to the Repository through `CameraBridge`, because Hilt cannot inject into an enum.

### 3.2 Architecture
```mermaid
graph TD
    UI["CameraXActivity"] --> VM["CameraXViewModel"]
    VM --> Dispatcher["CameraUseCaseDispatcher"]
    Dispatcher --> UC["CameraUseCase"]
    UC --> IRepo["CameraRepository"]
    Repo["CameraRepositoryImpl"] -->|implements| IRepo
    Repo --> Provider["ProcessCameraProvider"]
    Repo --> MS["MediaStore"]
    Repo -->|status, last photo| VM
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class CameraXActivity {
        -ActivityDemoCameraxBinding mBinding
        -CameraXViewModel mViewModel
        -initCamera()
        -viewLastPhoto(Uri uri)
        -allPermissionsGranted() boolean
    }
    class CameraXViewModel {
        -MutableLiveData mViewPhotoEvent
        -MutableLiveData mLensFacing
        -CameraUseCaseDispatcher mDispatcher
        +initializeCamera(LifecycleOwner lifecycleOwner, SurfaceProvider surfaceProvider)
        +switchCamera()
        +performCapture()
        +triggerViewPhoto()
        +onViewPhotoHandled()
    }
    class CameraUseCaseDispatcher {
        -CameraRepository mRepository
        +startCamera(LifecycleOwner lifecycleOwner, SurfaceProvider surfaceProvider, int lensFacing)
        +capturePhoto()
        +getCameraStatus() LiveData
        +getLastPhotoUri() LiveData
    }
    class CameraBridge {
        <<interface>>
        +getRepository() CameraRepository
    }
    class CameraUseCase {
        <<enumeration>>
        START_CAMERA
        CAPTURE_PHOTO
        GET_STATUS
        GET_LAST_PHOTO
        +execute(CameraBridge bridge, Object... args)* T
    }
    class CameraRepository {
        <<interface>>
        +startCamera(LifecycleOwner lifecycleOwner, SurfaceProvider surfaceProvider, int lensFacing)
        +takePhoto()
        +getStatusText() LiveData
        +getLastPhotoUri() LiveData
    }
    class CameraRepositoryImpl {
        -ImageCapture mImageCapture
        -MutableLiveData mStatusText
        -MutableLiveData mLastPhotoUri
    }

    CameraXActivity --> CameraXViewModel : observes
    CameraXViewModel --> CameraUseCaseDispatcher : uses
    CameraBridge <|.. CameraUseCaseDispatcher : implements
    CameraUseCaseDispatcher --> CameraUseCase : runs
    CameraUseCase --> CameraBridge : gets the repository
    CameraUseCaseDispatcher --> CameraRepository : provides
    CameraRepository <|.. CameraRepositoryImpl : implements
```

### 3.4 Interaction Design
1. **Start**: The Activity observes the selected camera. When the value changes and the permission is granted, it starts the camera.
2. **Bind**: The Repository unbinds the old use cases and binds `Preview` and `ImageCapture` to the lifecycle.
3. **Switch**: The button changes the selected camera, which starts step 1 again.
4. **Capture**: The Repository creates a `MediaStore` entry, takes the photo, and publishes its URI.
5. **View**: The ViewModel sends an event, and the Activity opens the photo in another app.

### 3.5 State Design
- **Selected camera**: Rear or front, in the ViewModel.
- **Status text**: Ready, saved, or an error, in the Repository.
- **View event**: Set to true by the button, and reset to false after it is handled.
- The view button is enabled only when a photo exists.

### 3.6 Data Design
- Photos are saved with `MediaStore`, so they appear in the gallery. The name is the date and time.
- On API 29+, the folder is `Pictures/CameraX-Image`.

---

## 4. Implementation

### 4.1 Key Components
- **`CameraXActivity`**: Handles the permission, the preview view, and opening the photo.
- **`CameraXViewModel`**: Holds the selected camera and the view event.
- **`CameraUseCaseDispatcher`**: Gives the ViewModel typed methods for the use cases.
- **`CameraRepositoryImpl`**: Binds the camera and saves photos.

### 4.2 Android APIs Used
- `androidx.camera.lifecycle.ProcessCameraProvider`
- `androidx.camera.core.Preview`, `ImageCapture`, and `CameraSelector`
- `androidx.camera.view.PreviewView`
- `android.provider.MediaStore`

### 4.3 Permissions & Configuration
- `android.permission.CAMERA`, requested at runtime
- The CameraX libraries `core`, `camera2`, `lifecycle`, and `view` are added in `app/build.gradle`.

### 4.4 Lifecycle Management
- CameraX opens the camera when the Activity starts and closes it when the Activity stops.
- The Repository is a singleton, so the last photo and status are still there when the screen is opened again.

### 4.5 Error Handling
- Errors while getting the camera provider or taking a photo are shown in the status text.
- A capture before the camera is ready is ignored.
- If no app can open the photo, a toast says so.

---

## 5. Verification

### 5.1 Test Scenarios
- Take a photo with each camera, and open it.
- Switch the camera several times.
- Deny the permission.
- Leave the screen and return.
- The module has no automated tests yet.

### 5.2 Expected Results
- The preview follows the selected camera.
- The photo appears in the gallery, and the status shows that it was saved.
- Returning to the screen shows the preview again.

### 5.3 Known Limitations
- Saving works on API 29+. Older versions need a storage permission that the app does not request.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [CameraX Image Capture](https://developer.android.com/media/camera/camerax/take-photo)
- [ProcessCameraProvider Reference](https://developer.android.com/reference/androidx/camera/lifecycle/ProcessCameraProvider)
