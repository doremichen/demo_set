| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-STO-001 |
| **Title** | File Explore Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# File Explore Demo Design Document

This document outlines the architecture, design, and implementation details for the **File Explore Demo** module (`com.adam.app.demoset.filemanager`) in DemoApp. It showcases local file system navigation, directory traversal, file operations, and MVVM architecture.

---

## 1. Overview

### 1.1 Purpose
The File Explore Demo demonstrates how to traverse local device storage, list files and folders, query metadata, and handle file read/write operations securely using Android storage APIs.

### 1.2 Scope
- Directory traversal and recursive file listing.
- File metadata retrieval (size, modified date, MIME type).
- Storage permission handling (`READ_EXTERNAL_STORAGE` / scoped storage access).
- Clean separation between UI (`FileExploreAct`), ViewModel (`FileExploreViewModel`), and utility operations (`FileUtils`).

### 1.3 Learning Objectives
- Master file system traversal on Android.
- Understand scoped storage rules and file utility encapsulation.
- Implement reactive MVVM state updates for file list rendering.

### 1.4 References
- [Android Storage Documentation](https://developer.android.com/training/data-storage)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Display the contents (files and folders) of the current directory.
- **FR-02**: Allow users to click a folder to navigate into it, and navigate back to parent directories.
- **FR-03**: Display file details such as name, size, and modification date.
- **FR-04**: Handle storage permission requests gracefully.

### 2.2 Non-Functional Requirements
- **NFR-01**: Non-blocking asynchronous file loading using coroutines or background worker threads.
- **NFR-02**: Clean MVVM architecture with clear separation of concerns.

### 2.3 Use Cases
- **UC-01**: Browse Directory - loads child files and updates UI state.
- **UC-02**: Open File / Folder - navigates into subdirectories or triggers viewer intents.

---

## 3. Design

### 3.1 Design Overview
- **Presentation Layer**: `FileExploreAct` and `FileExploreViewModel`.
- **Domain/Utility Layer**: `FileUtils` encapsulating file system operations.

### 3.2 Architecture
```mermaid
graph TD
    UI["FileExploreAct"] --> VM["FileExploreViewModel"]
    VM --> Util["FileUtils"]
    Util --> FS["File System / Storage"]
    FS --> Util
    Util --> VM
    VM --> UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class FileExploreAct {
        -FileExploreViewModel mViewModel
        #onCreate(Bundle savedInstanceState)
    }
    class FileExploreViewModel {
        -MutableLiveData mFileList
        +loadDirectory(File directory)
        +navigateToParent()
    }
    class FileUtils {
        +getDirectoryFiles(File dir) List~File~
        +formatFileSize(long size) String
    }

    FileExploreAct --> FileExploreViewModel : observes
    FileExploreViewModel --> FileUtils : uses
```

### 3.4 Interaction Design
1. Activity launches and requests root/external storage path from ViewModel.
2. ViewModel invokes `FileUtils` to list files.
3. Results are posted to `LiveData` and rendered in the Activity's adapter.

### 3.5 State Design
- Loading state, Directory Display state, Error state (permission denied).

### 3.6 Data Design
- File list models mapped directly from `java.io.File`.

---

## 4. Implementation

### 4.1 Key Components
- `FileExploreAct`: Activity hosting the file explorer UI.
- `FileExploreViewModel`: Manages current directory and file list state.
- `FileUtils`: Utility class for file queries and formatting.

### 4.2 Android APIs Used
- `java.io.File`, `android.os.Environment`

### 4.3 Permissions & Configuration
- `READ_EXTERNAL_STORAGE` / MANAGE_EXTERNAL_STORAGE where applicable.

### 4.4 Lifecycle Management
- State persistence across configuration changes via ViewModel.

### 4.5 Error Handling
- Catch `SecurityException` and `NullPointerException` on inaccessible directories.

---

## 5. Verification

### 5.1 Test Scenarios
- Launch file explorer, verify root files list correctly, tap folder to navigate.

### 5.2 Expected Results
- Smooth directory navigation without ANRs.

### 5.3 Known Limitations
- Restricted access on Android 11+ scoped storage for arbitrary paths without proper permissions.

---

## 6. References
- [Android Storage Best Practices](https://developer.android.com/training/data-storage/shared)
