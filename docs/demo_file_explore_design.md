| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-001 |
| **Title** | File Explore Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# File Explore Demo Design Document

This document outlines the architecture, design, and implementation details for the **File Explore Demo** module (`com.adam.app.demoset.filemanager`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to get access to the shared storage on different Android versions, browse its folders, and open a file with another app.

### 1.2 Scope
- Check and request the storage access, which differs before and after API 30.
- List the visible files and folders, starting at the root of the shared storage.
- Open a file in another app through a `FileProvider`.
- Out of scope: creating, copying, renaming, or deleting files, and showing the size or the date of a file.

### 1.3 Learning Objectives
- Know the difference between `READ_EXTERNAL_STORAGE`, legacy storage, and All Files Access.
- Request access with the Activity Result API.
- Share a file with a content URI instead of a file path.
- Keep the current folder in a ViewModel.

### 1.4 References
- [Android Storage](https://developer.android.com/training/data-storage)
- [Manage All Files](https://developer.android.com/training/data-storage/manage-all-files)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show an explanation and a button when the storage access is missing.
- **FR-02**: Open the correct permission page or dialog for the Android version.
- **FR-03**: List the files and folders of the current folder, without hidden ones.
- **FR-04**: Open a folder when it is tapped.
- **FR-05**: Show a link to the parent folder, except in the root folder.
- **FR-06**: Open a tapped file in an app that the user can choose.
- **FR-07**: Show an "about" dialog from the toolbar menu.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the current folder across configuration changes.
- **NFR-02**: Check the access again each time the screen is resumed.
- **NFR-03**: Give other apps only temporary read access to the opened file.

### 2.3 Use Cases
- **UC-01**: Grant Storage Access (`FileUtils`)
- **UC-02**: Browse Folder (`FileExploreViewModel`)
- **UC-03**: Open File (`FileUtils`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `FileExploreAct` and `FileExploreViewModel`. The layout is bound to the ViewModel.
- **Utility**: `FileUtils` has static methods for permissions, file lists, and opening files.
- There is no Domain or Data layer. The ViewModel calls `FileUtils` directly.

### 3.2 Architecture
```mermaid
graph TD
    UI["FileExploreAct"] --> VM["FileExploreViewModel"]
    VM -->|access check, file list| Util["FileUtils"]
    UI -->|request access, open file| Util
    Util --> FS["Shared storage"]
    Util --> Provider["FileProvider"]
    Provider --> Other["Other app"]
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class FileExploreAct {
        -FileExploreViewModel mViewModel
        -ActivityResultLauncher mManageStorageLauncher
        -ActivityResultLauncher mReadStorageLauncher
        -ArrayAdapter mAdapter
        -setupUi()
        -observeViewModel()
        -showAboutDialog()
    }
    class FileExploreViewModel {
        -MutableLiveData mFiles
        -MutableLiveData mDisplayItems
        -MutableLiveData mPermissionViewVisibility
        -MutableLiveData mLegacyStorageViewVisibility
        -MutableLiveData mFilesTreeViewVisibility
        -MutableLiveData mOpenFileEvent
        +updateState()
        +open(File selectedItem)
        +getFileAt(int position) File
        +resetOpenFileEvent()
    }
    class FileUtils {
        <<abstract>>
        +requestStorageAccess(String packageName, ActivityResultLauncher manageStorageLauncher, ActivityResultLauncher readStorageLauncher)$
        +hasStoragePermission(Context context)$ boolean
        +getFiles(File selectedItem)$ List
        +openFile(Context context, File selectedItem)$
    }
    FileExploreAct --> FileExploreViewModel : observes
    FileExploreAct ..> FileUtils : requests access, opens files
    FileExploreViewModel ..> FileUtils : checks access, lists files
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as FileExploreAct
    participant VM as FileExploreViewModel
    participant Util as FileUtils
    UI->>VM: updateState() in onResume()
    VM->>Util: hasStoragePermission()
    alt access is missing
        VM->>UI: show the permission view
        User->>UI: tap the permission button
        UI->>Util: requestStorageAccess()
    else access is granted
        VM->>Util: getFiles(root)
        VM->>UI: display items
    end
    User->>UI: tap a file
    UI->>VM: open(file)
    VM->>UI: open file event
    UI->>Util: openFile()
```

### 3.5 State Management
The screen shows one of three views. The ViewModel publishes the visibility of each view:

| State | Condition |
| :--- | :--- |
| Permission view | The access is missing. |
| Legacy warning | API 29 only: the access is granted, but legacy storage is off. |
| File list | All other cases. |

- The open file event is a normal `LiveData`. The Activity sets it back to null after use, so it is not handled twice.

### 3.6 Data Design
- `mFiles` holds the `File` objects, and `mDisplayItems` holds the texts in the same order. The position in the list connects both.
- Outside the root folder, the first item is the parent folder.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`FileExploreAct`**: Shows the list and starts the permission requests.
- **`FileExploreViewModel`**: Holds the current folder and decides which view is shown.
- **`FileUtils`**: Permission, list, and open functions.

The layout file is named `activity_demo_data_binding_ex.xml`.

### 4.2 Android APIs Used
- `java.io.File` and `Environment.getExternalStorageDirectory()`
- `AppOpsManager` and `Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` (API 30+)
- `FileProvider`, `MimeTypeMap`, and `Intent.ACTION_VIEW`
- Activity Result API and Data Binding

### 4.3 Permissions & Configuration

| Version | Needed access |
| :--- | :--- |
| API 24-29 | `READ_EXTERNAL_STORAGE`, as a runtime permission. On API 29, `requestLegacyExternalStorage="true"` is also needed. |
| API 30+ | `MANAGE_EXTERNAL_STORAGE`, granted on a settings page |

- The `FileProvider` is declared in the manifest. Its paths are in `provider_paths.xml` and include the whole shared storage.
- The Activity is declared with `exported="true"`.

### 4.4 Lifecycle Handling
- `onResume()` and both permission results call `updateState()`.
- The root folder is loaded only if no list exists. So the user stays in the same folder after returning to the screen, but the list is not refreshed.

### 4.5 Error Handling
- An empty or unreadable folder shows a "no file" toast, and the user stays in the current folder.
- Files with an unknown type are opened as `text/plain`.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen without the storage access.
2. Tap the button and grant the access.
3. Open a folder, then tap the parent link.
4. Tap an empty folder.
5. Tap an image file.

### 5.2 Expected Results
1. The explanation and the button are shown.
2. The files of the root folder are listed.
3. The content of the folder is shown, then the root folder again.
4. A toast is shown, and the list does not change.
5. The image opens in another app.

### 5.3 Known Limitations
- The back key closes the screen. It does not go to the parent folder.
- An empty folder cannot be opened.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Share Files with FileProvider](https://developer.android.com/training/secure-file-sharing)
- [Storage Use Cases](https://developer.android.com/training/data-storage/use-cases)
