| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-AI-002 |
| **Title** | ML Kit Demo Design Document |
| **Category** | AI / ML |
| **Status** | Approved |

# ML Kit Demo Design Document

This document outlines the architecture, design, and implementation details for the **ML Kit Demo** module (`com.adam.app.demoset.mlkit`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to analyze live camera images on the device with ML Kit: barcodes, faces, and text.

### 1.2 Scope
- Show the camera preview with CameraX.
- Switch between three modes: barcode, face, and text.
- Show the last result as text.
- Out of scope: drawing frames around the detected objects, face recognition, and analysis of saved photos.

### 1.3 Learning Objectives
- Connect the CameraX `ImageAnalysis` use case with ML Kit.
- Convert an `ImageProxy` to an `InputImage` with the correct rotation.
- Close each image after the analysis, so that the next one can arrive.
- Use the Strategy pattern with an enum.

### 1.4 References
- [ML Kit](https://developers.google.com/ml-kit)
- [CameraX Image Analysis](https://developer.android.com/media/camera/camerax/analyze)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Request the camera permission when the screen opens. Close the screen if it is denied.
- **FR-02**: Show the camera preview.
- **FR-03**: Read barcodes with the back camera (default mode).
- **FR-04**: Detect faces with the front camera.
- **FR-05**: Read text with the back camera.
- **FR-06**: Show the content of the barcode or text, or a message if a face is found.

### 2.2 Non-Functional Requirements
- **NFR-01**: Analyze images outside the main thread.
- **NFR-02**: Skip old images if the analysis is slower than the camera.
- **NFR-03**: Create a detector only when its mode is used.

### 2.3 Use Cases
- **UC-01**: Start Camera (`MLKitViewModel`)
- **UC-02**: Switch Mode (`MLKitViewModel`)
- **UC-03**: Scan Barcode (`VisionDetectionMode.BARCODE`)
- **UC-04**: Detect Face (`VisionDetectionMode.FACE`)
- **UC-05**: Recognize Text (`VisionDetectionMode.TEXT`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `MLKitActivity` and `MLKitViewModel`, connected with Data Binding.
- **Controller**: `MLKitAnalyzer` receives the camera images and passes them to the current mode.
- **Strategy**: The enum `VisionDetectionMode` has one constant for each mode. Each constant knows its camera and its ML Kit detector.
- The demo has no domain layer, and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["MLKitActivity"] --> VM["MLKitViewModel"]
    VM --> CP["ProcessCameraProvider"]
    CP --> Preview["Preview"]
    CP --> IA["ImageAnalysis"]
    IA -->|ImageProxy| An["MLKitAnalyzer"]
    An --> Mode["VisionDetectionMode"]
    Mode --> Det["ML Kit detector"]
    Mode -->|result| An
    An -->|MLKitListener| VM
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class MLKitActivity {
        -MLKitViewModel mViewModel
        -startCamera()
        -allPermissionsGranted() boolean
    }
    class MLKitViewModel {
        -MutableLiveData mMode
        -MutableLiveData mResultText
        -ExecutorService mAnalysisExecutor
        -MLKitAnalyzer mAnalyzer
        -LifecycleOwner mLifecycleOwner
        -SurfaceProvider mSurfaceProvider
        +setMode(int modeIndex)
        +startCamera(LifecycleOwner lifecycleOwner, SurfaceProvider surfaceProvider)
        -bindPreview(ProcessCameraProvider cameraProvider, LifecycleOwner lifecycleOwner, SurfaceProvider surfaceProvider)
    }
    class MLKitAnalyzer {
        -MLKitListener mListener
        -VisionDetectionMode mMode
        +setMode(VisionDetectionMode mode)
        +analyze(ImageProxy imageProxy)
        +close()
    }
    class MLKitListener {
        <<interface>>
        +onResult(int resId, Object[] args)
        +onError(String error)
    }
    class VisionDetectionMode {
        <<enumeration>>
        BARCODE
        FACE
        TEXT
        +getLensFacing() int
        +process(InputImage image, ImageProxy imageProxy, StrategyCallback callback)*
        +close()*
        +closeAll()$
    }
    class StrategyCallback {
        <<interface>>
        +onResult(int resId, Object[] args)
        +onError(String error)
    }
    MLKitActivity --> MLKitViewModel : observes
    MLKitViewModel --> MLKitAnalyzer : uses
    MLKitAnalyzer --> VisionDetectionMode : current mode
    MLKitAnalyzer --> MLKitListener : reports
    VisionDetectionMode ..> StrategyCallback : reports
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as MLKitViewModel
    participant Cam as CameraX
    participant An as MLKitAnalyzer
    participant Mode as VisionDetectionMode
    User->>VM: tap Face
    VM->>An: setMode(FACE)
    VM->>Cam: unbind, then bind the front camera
    loop each camera image
        Cam->>An: analyze(imageProxy)
        An->>Mode: process(image, imageProxy, callback)
        Mode-->>An: onResult if something is found
        An-->>VM: onResult
        VM->>VM: update the result text
        Mode->>Cam: close the image
    end
```

### 3.5 State Management
- `mMode` is the current mode, and `mResultText` is the text on the screen.
- The ViewModel keeps the lifecycle owner and the surface of the preview, so that it can start the camera again after a mode change.
- The text changes only when something is found. The last result stays on the screen if the object is gone.

### 3.6 Data Design

| Mode | Index | Camera | Detector |
| :--- | :--- | :--- | :--- |
| `BARCODE` | 0 | back | `BarcodeScanner` |
| `FACE` | 1 | front | `FaceDetector` |
| `TEXT` | 2 | back | `TextRecognizer` (Latin letters) |

- The layout calls `setMode()` with the index, so the order of the enum must not change.
- Images and results are not saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`MLKitActivity`**: Handles the permission, and gives the preview surface to the ViewModel.
- **`MLKitViewModel`**: Binds the camera use cases, and keeps the mode and the result.
- **`MLKitAnalyzer`**: Converts the camera image and calls the current mode.
- **`VisionDetectionMode`**: Creates the detector, handles its result, and closes the image.

### 4.2 Android APIs Used
- CameraX 1.4.1: `ProcessCameraProvider`, `Preview`, `ImageAnalysis`, and `PreviewView`
- ML Kit: `BarcodeScanning`, `FaceDetection`, and `TextRecognition`

### 4.3 Permissions & Configuration
- Runtime permission: `CAMERA`.
- The three ML Kit libraries include their models in the app, so no download is needed.
- `ImageAnalysis` uses `STRATEGY_KEEP_ONLY_LATEST`.

### 4.4 Lifecycle Handling
- CameraX is bound to the lifecycle of the Activity, so the camera stops when the screen is not visible.
- `onCleared()` stops the analysis thread and closes all detectors. The enum constants create new detectors when they are used again.

### 4.5 Error Handling
- If the permission is denied, a toast is shown and the screen closes.
- Errors of a detector are shown as text. The image is closed also after an error.
- An error while getting the camera provider is only written to the log. An error while binding the camera is not caught.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on a real device:
1. Open the screen and allow the camera.
2. Point the camera at a QR code.
3. Tap Face and look at the front camera.
4. Tap Text and point the camera at an English text.
5. Open the screen again after the permission was denied.

### 5.2 Expected Results
1. The preview of the back camera is shown.
2. The content of the QR code is shown.
3. The front camera is used, and "Face detected!" is shown.
4. The text is shown.
5. The permission is requested again, or the screen closes with a toast.

### 5.3 Known Limitations
- On a device without a front camera, the face mode crashes the app, because the error of CameraX is not caught.
- Chinese text is not recognized. It needs another ML Kit library.
- An old result stays on the screen after the object is gone.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Barcode Scanning](https://developers.google.com/ml-kit/vision/barcode-scanning/android)
- [Face Detection](https://developers.google.com/ml-kit/vision/face-detection/android)
- [Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2/android)
