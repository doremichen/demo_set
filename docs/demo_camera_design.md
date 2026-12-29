| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-004 |
| **Title** | Camera 2 Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Camera 2 Demo Design Document

This document outlines the architecture, design, and implementation details for the **Camera 2 Demo** module (`com.adam.app.demoset.camera2`) in DemoApp. It shows a camera preview and takes pictures with the low-level Camera2 API.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to control a camera with the Camera2 API, including focus and exposure steps before taking a picture.

### 1.2 Scope
- Show a preview from the rear or front camera.
- Take a JPEG picture, and open it in another app.
- Out of scope: video recording (see [demo_video_record_design.md](demo_video_record_design.md)), manual exposure, and the gallery.

### 1.3 Learning Objectives
- Open a camera and create a capture session on a background thread.
- Lock the focus and measure the exposure before a capture.
- Model the capture steps with the State pattern.
- Combine Clean Architecture and an enum of use cases with a hardware API.

### 1.4 References
- [Camera2 Overview](https://developer.android.com/media/camera/camera2)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)
- [class_design_diagram.puml](../app/src/main/java/com/adam/app/demoset/camera2/class_design_diagram.puml) and [state_diagram.puml](../app/src/main/java/com/adam/app/demoset/camera2/state_diagram.puml)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the preview after the camera permission is granted.
- **FR-02**: Switch between the front and rear cameras with the menu.
- **FR-03**: Take a picture and save it as a JPEG file.
- **FR-04**: Open the last picture in another app.
- **FR-05**: Show a toast after the capture and after saving. On a camera error, show the code and close the screen.

### 2.2 Non-Functional Requirements
- **NFR-01**: Run camera callbacks and file writing on a background thread.
- **NFR-02**: Close the camera when the screen is paused.
- **NFR-03**: Keep only weak references to the view and the callback in the singleton controller.
- **NFR-04**: Scale the preview without distortion.

### 2.3 Use Cases
- **UC-01**: Preview Camera (`OPEN_CAMERA`, `CLOSE_CAMERA`)
- **UC-02**: Take Picture (`CAPTURE_PICTURE`)
- **UC-03**: Show Picture (`DemoCamera2Act2`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoCamera2Act2` and `Camera2ViewModel`.
- **Domain**: The `CameraUseCase` enum (one constant for each action), `CameraUseCaseBridge`, `ICameraRepository`, and `CameraRepositoryCallback`.
- **Data**: `CameraRepositoryImpl` passes calls to the controller and converts its callbacks.
- **Controller**: `MyCameraController` uses the Camera2 API. `CameraStateMachineImpl` and the `CameraState` classes decide the next capture step (State and Visitor patterns).
- Hilt provides all of these as singletons, except the ViewModel.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoCamera2Act2"] --> VM["Camera2ViewModel"]
    VM --> Bridge["CameraUseCaseBridge"]
    Bridge --> UC["CameraUseCase"]
    UC --> IRepo["ICameraRepository"]
    Repo["CameraRepositoryImpl"] -->|implements| IRepo
    Repo --> Ctrl["MyCameraController"]
    Ctrl --> SM["CameraStateMachineImpl"]
    Ctrl --> API["Camera2 API"]
    Ctrl -->|callback| Repo
    Repo -->|CameraRepositoryCallback| VM
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoCamera2Act2 {
        -boolean mCanOpenCamera
        -Camera2ViewModel mViewModel
        -onResult()
        -playImageIntent() Intent
    }
    class Camera2ViewModel {
        -CameraUseCaseBridge mUseCaseBridge
        +openCamera(Context context, int facing)
        +closeCamera()
        +switchCamera(Context context, boolean isFront)
        +capturePicture()
        +performShowResult()
        +getPath() String
    }
    class CameraUseCaseBridge {
        +execute(CameraUseCase useCase, Object... args)
    }
    class CameraUseCase {
        <<enumeration>>
        START_THREAD
        STOP_THREAD
        OPEN_CAMERA
        CLOSE_CAMERA
        CAPTURE_PICTURE
        SET_PREVIEW_CONTENT
        CONFIGURE_TRANSFORM
        REGISTER_CALLBACK
        UNREGISTER_CALLBACK
        +execute(ICameraRepository repository, Object... args)*
    }
    class ICameraRepository {
        <<interface>>
    }
    class CameraRepositoryCallback {
        <<interface>>
        +onCaptureDone()
        +onDeviceStateError(int code)
        +getPath() String
        +onSaveImageComplete()
    }
    class CameraRepositoryImpl {
        -ICameraController mCameraController
        -Map mCallbackMap
    }
    class ICameraController {
        <<interface>>
        +accept(CameraState visitor, CaptureResult result)
        +doCaptureStillPicture()
        +doRunPrecaptureSequence()
        +doUnlockFocus()
    }
    class MyCameraController {
        -ICameraStateMachine mStateMachine
        -CameraDevice mCameraDevice
        -CameraCaptureSession mCaptureSession
        -ImageReader mImageReader
    }
    class ICameraStateMachine {
        <<interface>>
        +processResult(CaptureResult result)
        +transitionTo(CameraState state)
        +reset()
    }
    class CameraStateMachineImpl {
        -CameraState mState
    }
    class CameraState {
        <<interface>>
        +visit(ICameraController controller, ICameraStateMachine stateMachine, CaptureResult result)
    }

    DemoCamera2Act2 --> Camera2ViewModel : observes
    Camera2ViewModel --> CameraUseCaseBridge : uses
    CameraRepositoryCallback <|.. Camera2ViewModel : implements
    CameraUseCaseBridge --> CameraUseCase : runs
    CameraUseCase --> ICameraRepository : calls
    ICameraRepository <|.. CameraRepositoryImpl : implements
    CameraRepositoryImpl --> ICameraController : delegates
    CameraRepositoryImpl --> CameraRepositoryCallback : reports to
    ICameraController <|.. MyCameraController : implements
    MyCameraController --> ICameraStateMachine : sends results
    ICameraStateMachine <|.. CameraStateMachineImpl : implements
    CameraStateMachineImpl --> CameraState : holds the current state
```

### 3.4 Interaction Design
1. **Preview**: When the view is ready, the ViewModel opens the camera. The controller selects the sizes, creates a session, and repeats the preview request.
2. **Capture**: The controller starts the auto focus. Each capture result goes to the current state, which selects the next step.
3. **Save**: The picture is taken, and `ImageReader` delivers the data. The controller asks the ViewModel for a file path and writes the file.
4. **Return**: The state machine resets, and the preview continues.
5. **Show**: The Activity opens the last file with a `FileProvider` URI.

### 3.5 State Design
```mermaid
stateDiagram-v2
    [*] --> PreviewState
    PreviewState --> WaitingLockState : capture starts
    WaitingLockState --> PictureTakenState : focus locked, exposure ready
    WaitingLockState --> WaitingPrecaptureState : focus locked, exposure not ready
    WaitingPrecaptureState --> WaitingNonPrecaptureState : exposure measuring
    WaitingNonPrecaptureState --> PictureTakenState : exposure done
    PictureTakenState --> PreviewState : reset
```

### 3.6 Data Design
- Pictures are saved in the app folder `files/images`, with the time in milliseconds as the name. They do not appear in the gallery.
- The ViewModel keeps the path of the last picture.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoCamera2Act2`**: Handles the permission, the preview view, the menu, and showing the picture.
- **`Camera2ViewModel`**: Runs the use cases and turns callbacks into `LiveData`.
- **`MyCameraController`**: Controls the camera, session, and image reader.
- **`CameraStateMachineImpl`**: Holds the capture state.
- **`CameraState`**: The five states are `PreviewState`, `WaitingLockState`, `WaitingPrecaptureState`, `WaitingNonPrecaptureState`, and `PictureTakenState`.

### 4.2 Android APIs Used
- `android.hardware.camera2.CameraManager`, `CameraDevice`, `CameraCaptureSession`, and `CaptureRequest`
- `android.media.ImageReader`
- `android.view.TextureView`
- `androidx.core.content.FileProvider`

### 4.3 Permissions & Configuration
- `android.permission.CAMERA`, requested at runtime
- The manifest requires the camera features, including `android.hardware.camera2.full`.
- `res/xml/provider_paths.xml` shares the `images/` folder.

### 4.4 Lifecycle Management
- The camera opens in `onResume()` or when the view is ready, and closes in `onPause()`.
- The background thread runs from `onCreate()`, or from the permission grant, until `onDestroy()`.
- `onCleared()` unregisters the callback.

### 4.5 Error Handling
- A `CameraAccessException` is written to Logcat.
- A device error shows its code and closes the screen.
- If there is no saved picture, a toast or dialog says so.

---

## 5. Verification

### 5.1 Test Scenarios
- Take a picture with each camera, in bright and dark places, and open it.
- Leave the screen and return.
- Tap the result button before taking a picture.
- The module has no automated tests yet.

### 5.2 Expected Results
- The preview is not distorted, and continues after a capture.
- The picture opens in another app.
- Returning to the screen shows the preview again.

### 5.3 Known Limitations
- After a picture is shown once, it cannot be shown again until a new one is taken.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Camera Capture Sessions and Requests](https://developer.android.com/media/camera/camera2/capture-sessions-requests)
- [CaptureResult Reference](https://developer.android.com/reference/android/hardware/camera2/CaptureResult)
