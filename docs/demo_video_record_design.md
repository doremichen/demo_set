| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-006 |
| **Title** | Video Record Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Video Record Demo Design Document

This document outlines the architecture, design, and implementation details for the **Video Record Demo** module (`com.adam.app.demoset.video`) in DemoApp. It records video with sound, using the Camera2 API and `MediaRecorder`.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to record a video by connecting a Camera2 session to `MediaRecorder`.

### 1.2 Scope
- Show a camera preview.
- Record video with sound, and show the recording time.
- Play the last video in another app.
- Out of scope: switching cameras, pausing a recording, and CameraX.

### 1.3 Learning Objectives
- Configure `MediaRecorder` with a surface as the video source.
- Use one session for the preview, and another for the preview together with the recording.
- Hide the difference between the two sessions with the Strategy pattern.
- Release the camera and recorder with the lifecycle.

### 1.4 References
- [MediaRecorder Overview](https://developer.android.com/media/platform/mediarecorder)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Ask for the camera and microphone permissions, and close the screen if one is denied.
- **FR-02**: Show the preview.
- **FR-03**: Start and stop the recording with one button.
- **FR-04**: Show the recording time and a blinking dot while recording.
- **FR-05**: Play the last video in another app.
- **FR-06**: Show messages for information, failures, and camera errors.

### 2.2 Non-Functional Requirements
- **NFR-01**: Run camera callbacks on a background thread.
- **NFR-02**: Stop the recording and release the camera when the screen is paused.
- **NFR-03**: Inject the dependencies with Hilt.

### 2.3 Use Cases
- **UC-01**: Control Camera (`CameraUseCase`)
- **UC-02**: Preview (`StartPreviewUseCase`)
- **UC-03**: Record Video (`RecordUseCase`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoVideoRecordAct` and `VideoRecordViewModel`, connected by Data Binding.
- **Domain**: Three use cases, `VideoRepository`, `VideoRecordListener`, and the `CaptureStrategy` interface.
- **Data**: `VideoRepositoryImpl` controls the camera and recorder. The two strategies supply the surfaces and settings of each session.
- The Repository restarts the preview itself, so the ViewModel receives `StartPreviewUseCase` but does not call it.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoVideoRecordAct"] --> VM["VideoRecordViewModel"]
    VM --> CUC["CameraUseCase"]
    VM --> RUC["RecordUseCase"]
    CUC --> IRepo["VideoRepository"]
    RUC --> IRepo
    Repo["VideoRepositoryImpl"] -->|implements| IRepo
    Repo --> Strategy["CaptureStrategy"]
    Repo --> Camera["Camera2 API"]
    Repo --> MR["MediaRecorder"]
    Repo -->|VideoRecordListener| VM
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoVideoRecordAct {
        -VideoRecordViewModel mViewModel
        -boolean mIsAllow
        -String mFilePath
        +onRecord(View v)
        +onPlayVideo(View v)
        +onExit(View v)
        -playVideo() Intent
    }
    class VideoRecordViewModel {
        -CameraUseCase mCameraUseCase
        -RecordUseCase mRecordUseCase
        -StartPreviewUseCase mStartPreviewUseCase
        +openCamera(TextureView textureView)
        +closeCamera()
        +toggleRecord()
        +updateTimer(long currentTime)
        +getPath() String
    }
    class CameraUseCase {
        +startThread()
        +stopThread()
        +openCamera(Context context, TextureView textureView)
        +closeCamera()
        +registerListener(VideoRecordListener listener)
        +unregisterListener(VideoRecordListener listener)
    }
    class RecordUseCase {
        +startRecord(Context context)
        +stopRecord()
        +isRecording() boolean
    }
    class StartPreviewUseCase {
        +execute()
    }
    class VideoRepository {
        <<interface>>
    }
    class VideoRecordListener {
        <<interface>>
        +onError(int result)
        +onFail(int resId)
        +onInfo(int resId)
        +getPath() String
    }
    class VideoRepositoryImpl {
        -MediaRecorder mRecorder
        -CameraDevice mDevice
        -CameraCaptureSession mPreviewSession
        -RecordState mRecordState
        +executeStrategy(Context context, CaptureStrategy strategy)
        -setUpVideoConfig()
    }
    class CaptureStrategy {
        <<interface>>
        +getTemplateType() int
        +getSurfaces() List
        +onConfigured(Builder builder)
        +onSessionStarted(Context context)
    }
    class PreviewCaptureStrategyImpl
    class RecordCaptureStrategyImpl

    DemoVideoRecordAct --> VideoRecordViewModel : observes
    VideoRecordListener <|.. VideoRecordViewModel : implements
    VideoRecordViewModel --> CameraUseCase : uses
    VideoRecordViewModel --> RecordUseCase : uses
    VideoRecordViewModel --> StartPreviewUseCase : holds
    CameraUseCase --> VideoRepository : calls
    RecordUseCase --> VideoRepository : calls
    StartPreviewUseCase --> VideoRepository : calls
    VideoRepository <|.. VideoRepositoryImpl : implements
    VideoRepositoryImpl --> VideoRecordListener : reports to
    VideoRepositoryImpl --> CaptureStrategy : runs
    CaptureStrategy <|.. PreviewCaptureStrategyImpl : implements
    CaptureStrategy <|.. RecordCaptureStrategyImpl : implements
```

### 3.4 Interaction Design
1. **Preview**: When the view is ready, the Repository opens the first camera and runs the preview strategy.
2. **Record**: The Repository gets a file path from the ViewModel, configures the recorder, and runs the record strategy. The recorder starts when the session is ready.
3. **Stop**: The Repository stops the recorder and runs the preview strategy again.
4. **Play**: The Activity opens the last file with a `FileProvider` URI.

### 3.5 State Design

| State | Preview strategy | Record strategy |
| :--- | :--- | :--- |
| Repository state | `STOP` | `START` |
| Camera template | `TEMPLATE_PREVIEW` | `TEMPLATE_RECORD` |
| Surfaces | Preview | Preview and recorder |

- The ViewModel keeps its own recording state for the UI. The play button appears after a recording stops.

### 3.6 Data Design
- Videos are saved in the app folder `files/videos`, with the time in milliseconds as the name. They do not appear in the gallery.
- Format: MPEG-4 with H.264 video (10 Mbps, 30 fps) and AAC sound.
- The video size is the first 4:3 size with a width of up to 1080 pixels, or the last listed size if there is none.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoVideoRecordAct`**: Handles permissions, the preview view, the timer, and playing the video.
- **`VideoRecordViewModel`**: Starts and stops the recording, and creates the file path.
- **`VideoRepositoryImpl`**: Controls the camera, sessions, and recorder.
- **`PreviewCaptureStrategyImpl`** and **`RecordCaptureStrategyImpl`**: Define the two session types.

### 4.2 Android APIs Used
- `android.media.MediaRecorder`
- `android.hardware.camera2.CameraManager`, `CameraDevice`, and `CameraCaptureSession`
- `android.view.TextureView`
- `androidx.core.content.FileProvider`

### 4.3 Permissions & Configuration
- `android.permission.CAMERA` and `android.permission.RECORD_AUDIO`, requested at runtime
- `res/xml/provider_paths.xml` shares the `videos/` folder.

### 4.4 Lifecycle Management
- The camera opens in `onResume()` or when the view is ready.
- `onPause()` stops a running recording, then closes the camera and releases the recorder.
- The background thread runs from `onCreate()` to `onDestroy()`.
- `onCleared()` unregisters the listener.

### 4.5 Error Handling
- A camera error shows a dialog that closes the screen.
- A failed session shows a dialog.
- A failed stop is written to Logcat.
- If there is no video to play, a toast says so.

---

## 5. Verification

### 5.1 Test Scenarios
- `VideoRecordManagerTest` in `test` (Robolectric) checks the thread, the default state, and the listener of the Repository.
- `VideoRecordManagerTest` in `androidTest` checks opening the camera, and the state after closing and stopping, on a device.
- Record a video, stop, and play it.
- Leave the screen while recording, then return and play the video.
- Deny one of the permissions.

### 5.2 Expected Results
- The video plays with sound and the correct orientation.
- The time and the dot show only while recording.
- Leaving the screen saves the recording, and returning shows the preview.

### 5.3 Known Limitations
- Only the first camera is used.
- The automated tests do not record a real video.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Camera Capture Sessions and Requests](https://developer.android.com/media/camera/camera2/capture-sessions-requests)
- [MediaRecorder Reference](https://developer.android.com/reference/android/media/MediaRecorder)
