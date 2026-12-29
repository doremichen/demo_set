| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-011 |
| **Title** | Graphics Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Graphics Demo Design Document

This document outlines the architecture, design, and implementation details for the **Graphics Demo** module (`com.adam.app.demoset.graphics`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates 2D drawing with `Canvas` and 3D drawing with OpenGL ES 3.0 on one screen. Each effect is a separate strategy.

### 1.2 Scope
- Draw a wave and a spiral with `Canvas`, and a colored cube with OpenGL ES.
- Switch between the three effects.
- Start and stop the animation.
- Out of scope: Vulkan, textures, lighting, and touch control.

### 1.3 Learning Objectives
- Draw a `Path` with a gradient shader in a custom view.
- Set up a `GLSurfaceView` with vertex and fragment shaders.
- Combine model, view, and projection matrices.
- Use the Strategy pattern for 2D and 3D effects.

### 1.4 References
- [Custom Drawing](https://developer.android.com/develop/ui/views/layout/custom-views/custom-drawing)
- [OpenGL ES](https://developer.android.com/develop/ui/views/graphics/opengl/about-opengl)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show the wave effect first, without animation.
- **FR-02**: Switch in the order wave, spiral, 3D cube, and wave again.
- **FR-03**: Start or stop the animation with one button, and update its text.
- **FR-04**: Keep the animation running when the effect is switched.
- **FR-05**: Show the name of the current effect.
- **FR-06**: Close the screen with the exit button.

### 2.2 Non-Functional Requirements
- **NFR-01**: Stop the animation when the screen is paused.
- **NFR-02**: Do not call `GLSurfaceView.onResume()` or `onPause()` before a renderer is set.
- **NFR-03**: Keep the current effect across configuration changes.
- **NFR-04**: Release the strategies when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Switch Effect (`GraphicsViewModel`, `GraphicsController`)
- **UC-02**: Toggle Animation (`GraphicsViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoGraphicsAct`, `GraphicsViewModel`, `AdvancedGraphicsView` (2D), and a `GLSurfaceView` (3D).
- **Core**: `GraphicsController` keeps the three strategies and the active one. The ViewModel owns the controller.
- **Strategies**: `WaveStrategy` and `SpiralStrategy` extend `BaseCanvasStrategy` and draw on a `Canvas`. `CubeStrategy` wraps `CubeRenderer`.
- The Activity gives the active strategy to the correct view. The layout shows only one of the two views.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoGraphicsAct"] --> VM["GraphicsViewModel"]
    VM --> Ctrl["GraphicsController"]
    Ctrl --> Wave["WaveStrategy"]
    Ctrl --> Spiral["SpiralStrategy"]
    Ctrl --> Cube["CubeStrategy"]
    Cube --> Renderer["CubeRenderer"]
    VM -->|activeStrategy| UI
    UI -->|2D strategy| View["AdvancedGraphicsView"]
    UI -->|renderer| GL["GLSurfaceView"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoGraphicsAct {
        -GraphicsViewModel mViewModel
        -boolean mIsGLRendererSet
        -setupGLPipeline(CubeStrategy strategy)
    }
    class GraphicsViewModel {
        +int EFFECT_WAVE$
        +int EFFECT_SPIRAL$
        +int EFFECT_3D$
        -MutableLiveData isAnimating
        -MutableLiveData effectType
        -MutableLiveData activeStrategy
        -GraphicsController mController
        +toggleAnimation()
        +switchEffect()
        +onActivityResume()
        +onActivityPause()
    }
    class GraphicsController {
        -SparseArray mStrategies
        -IGraphicsStrategy mCurrentStrategy
        -OnEffectChangedListener mListener
        -boolean mIsGlobalAnimating
        +setEffectType(int type)
        +setAnimating(boolean animating)
        +getCurrentStrategy() IGraphicsStrategy
        +release()
    }
    class IGraphicsStrategy {
        <<interface>>
        +onStart()
        +onStop()
        +setAnimating(boolean animating)
        +onRelease()
        +getEffectType() int
    }
    class BaseCanvasStrategy {
        <<abstract>>
        #Paint mPaint
        #Path mPath
        +draw(Canvas canvas, int width, int height, float phase)*
    }
    class WaveStrategy
    class SpiralStrategy
    class CubeStrategy {
        -CubeRenderer mRenderer
        +getRenderer() CubeRenderer
    }
    class CubeRenderer {
        -boolean mIsAnimating
        +onSurfaceCreated(GL10 gl, EGLConfig config)
        +onSurfaceChanged(GL10 gl, int width, int height)
        +onDrawFrame(GL10 gl)
    }
    class AdvancedGraphicsView {
        -BaseCanvasStrategy mActiveStrategy
        -float mPhase
        -ValueAnimator mAnimator
        +setStrategy(IGraphicsStrategy strategy)
        +setAnimating(boolean animating)
    }
    DemoGraphicsAct --> GraphicsViewModel : observes
    DemoGraphicsAct --> AdvancedGraphicsView : sets the 2D strategy
    GraphicsViewModel *-- GraphicsController : owns
    GraphicsController o-- IGraphicsStrategy : switches
    IGraphicsStrategy <|.. BaseCanvasStrategy
    IGraphicsStrategy <|.. CubeStrategy
    BaseCanvasStrategy <|-- WaveStrategy
    BaseCanvasStrategy <|-- SpiralStrategy
    CubeStrategy --> CubeRenderer : wraps
    AdvancedGraphicsView --> BaseCanvasStrategy : draws with
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as GraphicsViewModel
    participant Ctrl as GraphicsController
    participant UI as DemoGraphicsAct
    participant GL as GLSurfaceView
    User->>VM: switchEffect() from spiral to 3D
    VM->>Ctrl: setEffectType(EFFECT_3D)
    Ctrl->>Ctrl: onStop() of the old strategy
    Ctrl->>Ctrl: onStart() and setAnimating() of the new one
    Ctrl->>VM: onEffectChanged()
    VM->>UI: activeStrategy
    UI->>GL: setRenderer(), only the first time
    VM->>UI: effectType: the layout shows the 3D view
```

### 3.5 State Management
- `effectType` selects the visible view and the effect name. `activeStrategy` gives the Activity the object to draw with.
- `isAnimating` controls the `ValueAnimator` of the 2D view and the text of the button. The controller passes the same state to the active strategy, which is needed for the cube.
- A pause sets `isAnimating` to false, so the user must start the animation again after returning.

### 3.6 Data Design
- **2D**: `AdvancedGraphicsView` animates a phase from 0 to 1 in 2 seconds. Each strategy calculates its path from this phase.
- **3D**: The cube has 8 vertices with one color each, and 36 indices for 12 triangles. One rotation takes 4 seconds.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoGraphicsAct`**: Connects the strategies to the views, and passes the lifecycle on.
- **`GraphicsViewModel`**: Holds the state and chooses the next effect.
- **`GraphicsController`**: Creates the strategies, and switches between them.
- **`AdvancedGraphicsView`**: Runs the 2D animation and calls `draw()` of the strategy.
- **`WaveStrategy`**: Draws a sine curve with a rainbow gradient. **`SpiralStrategy`**: Draws a cyan spiral with two turns.
- **`CubeRenderer`**: Compiles the shaders and draws the cube.

### 4.2 Android APIs Used
- `Canvas`, `Path`, `Paint`, and `LinearGradient`
- `ValueAnimator`
- `GLSurfaceView`, `GLES30`, and `android.opengl.Matrix`
- Data Binding, `ViewModel`, and `LiveData`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The cube needs OpenGL ES 3.0. The manifest does not declare this, and the code does not check it.
- The Activity is declared with `exported="true"`.

### 4.4 Lifecycle Handling
- `onPause()` stops the animation first, then pauses the `GLSurfaceView`. `onResume()` resumes it.
- The renderer is set when the cube is shown for the first time. The flag `mIsGLRendererSet` prevents calls before that.
- `AdvancedGraphicsView` cancels its animator in `onDetachedFromWindow()`.
- `onCleared()` releases the controller and all strategies.

### 4.5 Error Handling
- `setEffectType()` ignores the effect that is already active.
- `AdvancedGraphicsView` ignores strategies that do not draw on a `Canvas`.
- Shader compile and link errors are not checked.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen.
2. Tap start.
3. Tap switch three times.
4. Go to the home screen and return while the cube is shown.
5. Change the system theme while the cube is shown.

### 5.2 Expected Results
1. A wave is shown and does not move.
2. The wave moves, and the button text changes to stop.
3. The spiral, the cube, and the wave are shown and keep moving.
4. The cube is shown again, but the animation is stopped.
5. The cube is still the current effect, and the animation is stopped.

### 5.3 Known Limitations
- The text on the screen mentions Vulkan, but the demo uses only OpenGL ES.
- When the animation stops, the cube jumps back to its start angle.
- The screen shows two title bars: the action bar of the theme and the toolbar of the layout.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [GLSurfaceView](https://developer.android.com/reference/android/opengl/GLSurfaceView)
- [Property Animation](https://developer.android.com/develop/ui/views/animations/prop-animation)
