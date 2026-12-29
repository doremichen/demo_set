| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-004 |
| **Title** | USB Device Storage Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# USB Device Storage Demo Design Document

This document outlines the architecture, design, and implementation details for the **USB Device Storage Demo** module (`com.adam.app.demoset.usb_storage`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to browse a USB stick that is connected to the phone, and copy files between the stick and the shared storage.

### 1.2 Scope
- Detect when a USB device is connected or removed.
- Ask the user for permission to use the device.
- Show the local files and the USB files in two lists.
- Copy a file in both directions, and show the progress.
- Out of scope: more than one USB device or partition, copying folders, and other types of USB devices.

### 1.3 Learning Objectives
- Work as a USB host with `UsbManager`.
- Request a USB permission with a `PendingIntent`.
- Read a USB file system with the libaums library.
- Run file work on a background thread, and publish the result with `LiveData`.

### 1.4 References
- [USB Host](https://developer.android.com/develop/connectivity/usb/host)
- [libaums](https://github.com/magnusja/libaums)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Ask for All Files Access on API 30 and later, and close the screen if it is refused.
- **FR-02**: List the files of the shared storage, with an icon and the size.
- **FR-03**: Read the USB stick when it is connected or when the refresh button is tapped.
- **FR-04**: Open a folder by tapping it, and go up with a button above each list.
- **FR-05**: Copy a tapped local file to the current USB folder, and a tapped USB file to the current local folder.
- **FR-06**: Show the progress of the copy in percent.
- **FR-07**: Clear the USB list when the stick is removed.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not read or copy files on the main thread.
- **NFR-02**: Run all file work one after another, because the USB file system must not be used in parallel.
- **NFR-03**: Unregister the receiver when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Grant USB Permission (`UsbHelper`, `USBBroadCastReceiver`)
- **UC-02**: Browse Files (`UsbViewModel`)
- **UC-03**: Copy File (`UsbViewModel`, `UsbHelper`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoUsbActivity`, `UsbViewModel`, and `FileListAdapter`.
- **Helper**: `UsbHelper` wraps `UsbManager` and libaums.
- **Receiver**: `USBBroadCastReceiver` handles each action with a constant of its private enum `UsbAction`, and reports to a `UsbListener`. The ViewModel implements this listener.
- `FileItem` is a common model for local and USB files, so both lists use the same adapter.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoUsbActivity"] --> VM["UsbViewModel"]
    VM --> Helper["UsbHelper"]
    VM -->|java.io.File| Local["Shared storage"]
    Helper --> Manager["UsbManager"]
    Helper --> Lib["libaums"]
    Lib --> Stick["USB stick"]
    System["USB broadcasts"] --> Rec["USBBroadCastReceiver"]
    Rec -->|UsbListener| VM
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoUsbActivity {
        -UsbViewModel mViewModel
        -FileListAdapter mLocalAdapter
        -FileListAdapter mUsbAdapter
        -ActivityResultLauncher mSettingsLauncher
        -checkAllFilesPermission() boolean
        -requestAllFilesPermission()
    }
    class UsbViewModel {
        -MutableLiveData mLocalFiles
        -MutableLiveData mUsbFiles
        -MutableLiveData mProgressText
        -MutableLiveData mCurrentLocalPath
        -MutableLiveData mErrorMessage
        -UsbHelper mUsbHelper
        -ExecutorService mExecutor
        +initUsbHelper()
        +loadLocalFiles(File directory)
        +updateUsbList()
        +loadUsbFiles(UsbFile folder)
        +copyFileToUsb(File from)
        +copyFileFromUsb(UsbFile from)
        +navigateUpLocal()
        +navigateUpUsb()
    }
    class UsbHelper {
        -UsbMassStorageDevice[] mDeviceList
        -USBBroadCastReceiver mUsbRev
        -UsbFile mCurrentFolder
        +getDeviceList() UsbMassStorageDevice[]
        +readFilesFrom(UsbFile folder) ArrayList
        +saveFileToUsb(File file, UsbFile saveFolder, DownloadListener listener) boolean
        +saveFileFromUsb(UsbFile usbFile, String savePath, DownloadListener listener) boolean
        +finishUsbHelper()
    }
    class USBBroadCastReceiver {
        -UsbListener mUsbListener
        +setListener(UsbListener listener)
        +onReceive(Context context, Intent intent)
    }
    class UsbListener {
        <<interface>>
        +onInsert(UsbDevice device)
        +onRemove(UsbDevice device)
        +onHavePermission(UsbDevice device)
        +onFail(UsbDevice device)
    }
    class FileListAdapter {
        -List mList
        +updateList(List newList)
        +toFileSizeInfo(long size)$ String
    }
    class FileItem {
        -String mName
        -String mSize
        -int mIconResId
        -Object mOriginalFile
        -boolean mIsDirectory
    }
    DemoUsbActivity --> UsbViewModel : observes
    DemoUsbActivity --> FileListAdapter : two lists
    UsbViewModel --> UsbHelper : uses
    UsbViewModel ..|> UsbListener : implements
    UsbHelper --> USBBroadCastReceiver : registers
    USBBroadCastReceiver --> UsbListener : reports
    FileListAdapter --> FileItem : shows
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant Rec as USBBroadCastReceiver
    participant VM as UsbViewModel
    participant Helper as UsbHelper
    participant UI as DemoUsbActivity
    User->>Rec: connect a USB stick
    Rec->>VM: onInsert()
    VM->>Helper: getDeviceList()
    opt permission is missing
        Helper->>User: requestPermission()
        Note over Rec,VM: planned result: onHavePermission(), see 5.3
    end
    VM->>Helper: readFilesFrom(device)
    Helper-->>VM: files of the root folder
    VM->>UI: USB list
    User->>UI: tap a local file
    UI->>VM: copyFileToUsb()
    VM->>Helper: saveFileToUsb()
    Helper-->>UI: progress through LiveData
    VM->>Helper: readFilesFrom(folder)
    VM->>UI: updated USB list
```

### 3.5 State Management
- `UsbViewModel` publishes both lists, the local path, the progress, and the error message.
- The current USB folder is stored in the ViewModel. It is null when no stick has been read, and then copying is rejected.
- A single-thread executor runs all file work, and a `Handler` posts the results to the main thread.

### 3.6 Data Design
- `FileItem` holds the name, the size as text, the icon, and the original file object (`File` or `UsbFile`).
- `FileIcon` is an enum in `FileListAdapter` that maps a file extension to an icon.
- Only the first device and its first partition are used.
- Files are copied in blocks of 8 KB. A file with the same name is replaced.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoUsbActivity`**: Handles the storage permission and the taps on both lists.
- **`UsbViewModel`**: Runs the file work, and reacts to the USB events.
- **`UsbHelper`**: Registers the receiver, requests the USB permission, and reads and writes USB files.
- **`USBBroadCastReceiver`**: Handles attach, detach, and the permission result.
- **`FileListAdapter`**: Shows a list, and formats file sizes.

### 4.2 Android APIs Used
- `UsbManager`, `UsbDevice`, and the USB attach and detach broadcasts
- `PendingIntent` for the permission result
- `IntentCompat.getParcelableExtra()` and `ContextCompat.registerReceiver()`
- `Environment.isExternalStorageManager()` (API 30+)
- libaums 0.7.4 for the USB file system

### 4.3 Permissions & Configuration
- `android.hardware.usb.host` is declared as a required feature.
- `MANAGE_EXTERNAL_STORAGE` is requested on API 30 and later.
- Before API 30, the screen does not request a storage permission.
- The USB permission is asked for each device by a system dialog.
- The Activity is declared with `exported="true"`.

### 4.4 Lifecycle Handling
- The receiver is registered with the application context when the storage access is confirmed, and unregistered in `onCleared()`.
- `onCleared()` also shuts down the executor. A running copy continues until it is finished.

### 4.5 Error Handling
- `IOException` is caught in `UsbHelper` and written to the log. The copy methods then return `false`.
- Copying without a USB stick, and a refused USB permission, show the "no USB device" message.
- Broadcasts with an unknown action are ignored.

---

## 5. Verification

### 5.1 Test Scenarios
`FileListAdapterTest` checks the size texts of `toFileSizeInfo()`. The rest has no automated tests yet. Manual checks with a USB stick:
1. Open the screen without All Files Access.
2. Connect a USB stick, and grant the USB permission.
3. Tap refresh.
4. Open a folder in both lists, and go up again.
5. Copy a small file in both directions.
6. Remove the stick.

### 5.2 Expected Results
1. A dialog explains the access and opens the settings page.
2. The files of the stick are shown.
3. The root folder of the stick is shown again.
4. Both lists change on their own.
5. The progress reaches 100%, and the file appears in the other list.
6. The USB list is empty.

At the moment, step 2 fails. See the first two known limitations.

### 5.3 Known Limitations
- The code reads the device directly after the permission request, before the user can answer. libaums then throws an exception, and the app crashes.
- The permission result does not reach the ViewModel, because the `PendingIntent` is immutable and the system cannot add the device to it.
- A stick that is already connected when the screen opens is shown only after a tap on refresh.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [UsbManager](https://developer.android.com/reference/android/hardware/usb/UsbManager)
- [Manage All Files](https://developer.android.com/training/data-storage/manage-all-files)
