| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-AI-001 |
| **Title** | TensorFlow Lite Demo Design Document |
| **Category** | AI / ML |
| **Status** | Approved |

# TensorFlow Lite Demo Design Document

This document outlines the architecture, design, and implementation details for the **TensorFlow Lite Demo** module (`com.adam.app.demoset.tflite`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to classify a photo on the device with TensorFlow Lite, without an internet connection.

### 1.2 Scope
- Load a MobileNet model from the assets with the TFLite Task Library.
- Choose a photo with the system picker, and classify it.
- Show the best results and the time that the model needed.
- Out of scope: live camera images, GPU acceleration, and training of a model.

### 1.3 Learning Objectives
- Create an `ImageClassifier` with options.
- Convert a `Bitmap` to a `TensorImage`.
- Load the model and run it outside the main thread.
- Release the classifier when it is no longer needed.

### 1.4 References
- [TFLite Image Classifier](https://ai.google.dev/edge/litert/libraries/task_library/image_classifier)
- Related demo: [demo_mlkit_design.md](demo_mlkit_design.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Load the model when the screen opens.
- **FR-02**: Choose a photo with a button, and show it.
- **FR-03**: Classify the photo directly after it is loaded.
- **FR-04**: Show up to three results with a score of at least 50 %, and the time in milliseconds.
- **FR-05**: Show a message if there is no result or an error.

### 2.2 Non-Functional Requirements
- **NFR-01**: Decode the photo, load the model, and run the model on background threads.
- **NFR-02**: Process the photo only on the device.
- **NFR-03**: Free the memory of the model when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Load Model (`TFLiteAnalyzer`)
- **UC-02**: Select Photo (`TFLiteActivity`)
- **UC-03**: Classify Photo (`TFLiteViewModel`, `TFLiteAnalyzer`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `TFLiteActivity` and `TFLiteViewModel`, connected with Data Binding.
- **Machine learning**: `TFLiteAnalyzer` wraps the `ImageClassifier`, and reports to a `ClassifierListener`.
- The shared class `ThreadHelper` runs the tasks in the background and calls back on the main thread.
- The demo has no domain layer, and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["TFLiteActivity"] -->|Bitmap| VM["TFLiteViewModel"]
    UI --> Picker["System picker"]
    VM --> Analyzer["TFLiteAnalyzer"]
    Analyzer --> Thread["ThreadHelper"]
    Thread --> IC["ImageClassifier"]
    IC --> Model["Model in assets"]
    Analyzer -->|ClassifierListener| VM
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class TFLiteActivity {
        -TFLiteViewModel mViewModel
        -ActivityResultLauncher mGetContent
        -processImage(Uri uri)
    }
    class TFLiteViewModel {
        -MutableLiveData mResultText
        -TFLiteAnalyzer mAnalyzer
        +getResultText() LiveData
        +analyzeImage(Bitmap bitmap)
    }
    class TFLiteAnalyzer {
        -ImageClassifier mImageClassifier
        -ThreadHelper mInitHelper
        -ThreadHelper mClassificationHelper
        +init(Context context, ClassifierListener listener)
        +classify(Bitmap bitmap, ClassifierListener listener)
        +release()
    }
    class ClassifierListener {
        <<interface>>
        +onError(String error)
        +onResults(List results, long inferenceTime)
    }
    TFLiteActivity --> TFLiteViewModel : observes
    TFLiteViewModel --> TFLiteAnalyzer : uses
    TFLiteViewModel ..|> ClassifierListener
    TFLiteAnalyzer --> ClassifierListener : reports
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as TFLiteActivity
    participant VM as TFLiteViewModel
    participant An as TFLiteAnalyzer
    VM->>An: init() when the ViewModel is created
    An->>An: load the model in the background
    User->>UI: tap Select Image, choose a photo
    UI->>UI: decode the photo in the background
    UI->>VM: analyzeImage(bitmap)
    VM-->>UI: Analyzing...
    VM->>An: classify(bitmap)
    An->>An: run the model in the background
    An-->>VM: onResults(results, time)
    VM-->>UI: result text
```

### 3.5 State Management
- `mResultText` is the only state: ready, analyzing, result, or error.
- `mImageClassifier` is null until the model is loaded. A photo that is selected before this shows an error.
- The photo is only in the `ImageView`. After a configuration change, the text is still shown, but the photo is not.

### 3.6 Data Design
- **Model**: `mobilenet_v2_1.0_224_quant.tflite` in the assets (about 3.4 MB, integer values, input size 224 x 224).
- **Labels**: The model file contains no metadata and no label list, and the app has no label file.
- Two more models are in the assets, but are not used.
- Nothing is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`TFLiteActivity`**: Opens the picker, decodes the photo, and shows it.
- **`TFLiteViewModel`**: Starts the classification and creates the result text.
- **`TFLiteAnalyzer`**: Creates, uses, and closes the `ImageClassifier`.
- **`ThreadHelper`**: Shared helper for one background task with callbacks.

### 4.2 Android APIs Used
- TFLite Task Library Vision 0.4.4: `ImageClassifier` and `TensorImage`
- `ActivityResultContracts.GetContent`
- `ImageDecoder` on API 28+, and `MediaStore.Images.Media.getBitmap()` before

### 4.3 Permissions & Configuration
- No permissions are needed. The picker gives access to the selected photo.
- `build.gradle` uses `noCompress "tflite"`, because the model is read directly from the APK.
- The TensorFlow Lite API is fixed to version 2.14.0, and `litert-api` is excluded to avoid duplicate classes.
- `tensorflow-lite-gpu` is a dependency, but the demo does not use the GPU.

### 4.4 Lifecycle Handling
- The model is loaded once for each ViewModel, with the application context.
- `onCleared()` stops running tasks and closes the classifier.

### 4.5 Error Handling
- Errors while loading or running the model are shown as text and written to the log.
- Errors while decoding the photo are shown as a toast.
- If a classification is still running, it is stopped before a new one starts.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Select a photo with one clear object, such as a dog.
2. Select a photo without a clear object.
3. Turn on airplane mode and repeat step 1.
4. Cancel the picker.

### 5.2 Expected Results
1. The photo, the time, and at least one result with a score are shown.
2. "No results found." is shown if no score reaches 50 %.
3. The result is the same.
4. Nothing changes.

### 5.3 Known Limitations
- The results have a score but probably no name, because the model has no label list.
- Photos are decoded in full size. A very large photo can use too much memory or crash the app when it is drawn.
- Before API 28, the rotation of the photo is ignored.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [TensorFlow Lite Metadata](https://ai.google.dev/edge/litert/models/metadata)
- [ImageDecoder](https://developer.android.com/reference/android/graphics/ImageDecoder)
