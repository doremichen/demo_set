| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-001 |
| **Title** | Animation Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Animation Demo Design Document

This document outlines the architecture, design, and implementation details for the **Animation Demo** module (`com.adam.app.demoset.animation`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to play and stop an animated GIF with a custom view based on `AnimatedImageDrawable`.

### 1.2 Scope
- Load a GIF from the app resources with `ImageDecoder`.
- Start and stop the animation with two buttons.
- Show a toast when the animation starts, stops, or fails.
- Out of scope: frame-by-frame animation, canvas animation, property animation, and GIFs from the network.

### 1.3 Learning Objectives
- Extend an `ImageView` and read a custom XML attribute.
- Decode an animated image with the API 28+ classes.
- Drive a custom view from a ViewModel with a Binding Adapter.
- Report view events back to the Activity with a listener.

### 1.4 References
- [AnimatedImageDrawable](https://developer.android.com/reference/android/graphics/drawable/AnimatedImageDrawable)
- [Create a Custom View](https://developer.android.com/develop/ui/views/layout/custom-views/create-view)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the first frame of the GIF when the screen opens.
- **FR-02**: Play the GIF in an endless loop when the start button is tapped.
- **FR-03**: Stop the GIF on the current frame when the stop button is tapped.
- **FR-04**: Show a toast when the animation starts or stops.
- **FR-05**: Show an error toast if there is no animation to play.
- **FR-06**: Close the screen with the exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the playing state across configuration changes.
- **NFR-02**: Stop the animation when the view is removed from its window.
- **NFR-03**: Do not crash on versions before API 28.

### 2.3 Use Cases
- **UC-01**: Play Animation (`GifViewModel`)
- **UC-02**: Stop Animation (`GifViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoGifAct`, `GifViewModel`, and the custom view `GifView`.
- The ViewModel holds only the wanted state (playing or not). The view owns the drawable.
- The shared `UIBindingAdapters` (package `utils`) connects both: it calls `play()` or `stop()` when the state changes.
- There is no Domain or Data layer, because the only data is one drawable resource.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoGifAct"] --> VM["GifViewModel"]
    Layout["activity_demo_gif.xml"] -->|start, stop| VM
    VM -->|isPlaying| Adapter["UIBindingAdapters"]
    Adapter -->|play, stop| View["GifView"]
    View --> Drawable["AnimatedImageDrawable"]
    View -->|GifStateListener| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoGifAct {
        -GifViewModel mViewModel
        +onPlayGif()
        +onStopGif()
        +onError(String msg)
    }
    class GifViewModel {
        -MutableLiveData mIsPlaying
        +isPlaying() LiveData
        +startPlayback()
        +stopPlayback()
        +togglePlayback()
    }
    class GifView {
        -GifStateListener mListener
        -AnimatedImageDrawable mAnimatedDrawable
        -boolean mIsPlaying
        +setGifStateListener(GifStateListener listener)
        +setGifResource(int srcId)
        +play()
        +stop()
    }
    class GifStateListener {
        <<interface>>
        +onPlayGif()
        +onStopGif()
        +onError(String msg)
    }
    class UIBindingAdapters {
        +setIsPlaying(GifView view, boolean isPlaying)$
    }
    DemoGifAct --> GifViewModel : creates and binds
    DemoGifAct ..|> GifStateListener : implements
    GifView --> GifStateListener : reports events
    UIBindingAdapters ..> GifView : plays or stops
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as GifViewModel
    participant Adapter as UIBindingAdapters
    participant View as GifView
    participant UI as DemoGifAct
    User->>VM: tap start: startPlayback()
    VM->>Adapter: isPlaying = true
    Adapter->>View: play()
    View->>View: start the drawable
    View->>UI: onPlayGif()
    UI->>User: toast
    User->>VM: tap stop: stopPlayback()
    VM->>Adapter: isPlaying = false
    Adapter->>View: stop()
    View->>UI: onStopGif()
    UI->>User: toast
```

### 3.5 State Management
- `GifViewModel.isPlaying` is the source of truth, and survives configuration changes.
- `GifView` keeps its own flag `mIsPlaying`, so repeated calls do nothing.
- On an error, the Activity calls `stopPlayback()`, so the state matches the view again.

### 3.6 Data Design
- The GIF is the local resource `animated_gif`. The layout sets it with the custom attribute `gifSrc`.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoGifAct`**: Sets up the binding and shows the toasts.
- **`GifViewModel`**: Holds the playing state.
- **`GifView`**: An `AppCompatImageView` that decodes and plays the GIF.
- **`UIBindingAdapters`**: Shared class. This demo uses its `isPlaying` adapter.

### 4.2 Android APIs Used
- `ImageDecoder` (API 28+)
- `AnimatedImageDrawable` (API 28+)
- `TypedArray` for the custom attribute
- Data Binding, `ViewModel`, and `LiveData`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is declared with `hardwareAccelerated="false"`, so the GIF is drawn in software. `AnimatedImageDrawable` also works with hardware acceleration.
- `gifSrc` is declared in `attrs.xml`.

### 4.4 Lifecycle Handling
- The GIF is decoded in the constructor of `GifView`, on the main thread.
- `onDetachedFromWindow()` stops the animation.
- After a configuration change, the new view starts playing again if the state is still true. The drawable starts from the first frame.

### 4.5 Error Handling
- Before API 28, `GifView` writes a log and loads nothing. The adapter ignores the state.
- `setGifResource()` catches decoding errors and reports them to the listener. While the layout is being inflated there is no listener yet, so such an error is only logged. The user sees an error after tapping start.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen on API 28 or later.
2. Tap start, then tap start again.
3. Tap stop, then tap start.
4. Change the system theme while the GIF is playing.
5. Open the screen on API 24-27 and tap start.

### 5.2 Expected Results
1. The first frame is shown and does not move.
2. The GIF plays, and the toast is shown only once.
3. The GIF stops on the current frame, then plays from the beginning.
4. The GIF plays again after the screen is recreated.
5. The app does not crash, but no image is shown.

### 5.3 Known Limitations
- The demo has no image and no message before API 28.
- A "stop" toast is also shown when the screen is closed while the GIF is playing.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [ImageDecoder](https://developer.android.com/reference/android/graphics/ImageDecoder)
- [Binding Adapters](https://developer.android.com/topic/libraries/data-binding/binding-adapters)
