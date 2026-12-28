| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-UI-001 |
| **Title** | Animation Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Animation Demo Design Document

This document outlines the architecture, design, and implementation details for the **Animation Demo** module (`com.adam.app.demoset.animation`) in DemoApp.

---

## 1. Overview
Demonstrates GIF rendering, custom canvas animations, and frame-by-frame drawable animations in Android.

---

## 2. Requirements
- **FR-01**: Render custom `GifView` and handle frame animations.

---

## 3. Design
```mermaid
graph TD
    UI["DemoGifAct"] --> VM["GifViewModel"]
    VM --> View["GifView"]
```

```mermaid
classDiagram
    class DemoGifAct
    class GifViewModel
    class GifView
    DemoGifAct --> GifViewModel
    DemoGifAct --> GifView
```

---

## 4. Implementation
- Custom `View` subclass overriding `onDraw()` with invalidate loops or animated drawables.

---

## 5. Verification
- Verify smooth animation playback without jank.

---

## 6. References
- [Android Animation Graphics Guide](https://developer.android.com/guide/topics/graphics/2d-graphics)
