| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-IPC-001 |
| **Title** | Share Provide Action Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Share Provide Action Demo Design Document

This document outlines the architecture, design, and implementation details for the **Share Provide Action Demo** module (`com.adam.app.demoset.shareprovider`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to share text or an image with other apps, with the system share sheet and with `ShareActionProvider` in the action bar.

### 1.2 Scope
- Build a share Intent for text or for a sample image.
- Share with a button, which opens the share sheet.
- Share with the icon in the action bar, which lists the target apps.
- Show a preview of the content.
- Out of scope: receiving shared content, sharing several files, and choosing an own image.

### 1.3 Learning Objectives
- Create an `ACTION_SEND` Intent with the correct MIME type and extras.
- Share a file with a content URI from `FileProvider` and a temporary read permission.
- Keep the Intent of a `ShareActionProvider` up to date.
- Compare the share sheet with the older `ShareActionProvider`.

### 1.4 References
- [Sharing Simple Data](https://developer.android.com/training/sharing/send)
- [Sharing Files](https://developer.android.com/training/secure-file-sharing)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Edit the text to share. A sample text is shown at the start.
- **FR-02**: Choose text or image with two chips.
- **FR-03**: Show a preview of the text or of the sample image.
- **FR-04**: Open the share sheet with the button.
- **FR-05**: Offer the same content through the share icon in the action bar.
- **FR-06**: Close the screen from the menu.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not share file paths. Other apps get only a content URI with read access.
- **NFR-02**: Keep the creation of the Intent outside the Activity.

### 2.3 Use Cases
- **UC-01**: Create Share Intent (`GetShareIntentUseCase`)
- **UC-02**: Prepare Sample Image (`ShareViewModel`)
- **UC-03**: Share with the Share Sheet (`DemoShareProvideAct`)
- **UC-04**: Share with the Action Bar (`ShareActionProvider`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoShareProvideAct` and `ShareViewModel`, connected with Data Binding.
- **Domain**: `GetShareIntentUseCase` converts a `ShareContent` to an Intent.
- There is no data layer. The ViewModel writes the sample image to the cache folder.
- Hilt creates the ViewModel and the use case.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoShareProvideAct"] --> VM["ShareViewModel"]
    VM --> UseCase["GetShareIntentUseCase"]
    VM -->|write sample image| Cache["Cache folder"]
    VM -->|content URI| FP["FileProvider"]
    VM -->|set Intent| SAP["ShareActionProvider"]
    UI -->|chooser| Sheet["Share sheet"]
    SAP --> Apps["Other apps"]
    Sheet --> Apps
    Apps -->|read image| FP
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoShareProvideAct {
        -ShareViewModel mViewModel
        -setupObservers()
        -setupListeners()
    }
    class ShareViewModel {
        -GetShareIntentUseCase mGetShareIntentUseCase
        -MutableLiveData mShareText
        -MutableLiveData mIsImageType
        -MutableLiveData mManualShareEvent
        -MutableLiveData mExitEvent
        -Intent mCurrentIntent
        -ShareActionProvider mShareActionProvider
        +setShareActionProvider(ShareActionProvider provider)
        +updateIntent()
        +onShareClicked()
        +onExitClicked()
        -prepareSampleImage() Uri
    }
    class GetShareIntentUseCase {
        +execute(ShareContent content) Intent
    }
    class ShareContent {
        -String mText
        -Uri mImageUri
        -boolean mIsImage
        +isImage() boolean
    }
    DemoShareProvideAct --> ShareViewModel : observes
    ShareViewModel --> GetShareIntentUseCase : uses
    ShareViewModel ..> ShareContent : creates
    GetShareIntentUseCase ..> ShareContent : reads
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoShareProvideAct
    participant VM as ShareViewModel
    participant UC as GetShareIntentUseCase
    participant Sys as Android system
    User->>UI: select the image chip
    UI->>VM: set the content type
    VM->>VM: prepareSampleImage()
    VM->>UC: execute(content)
    UC-->>VM: ACTION_SEND Intent
    VM->>VM: update the ShareActionProvider
    User->>UI: tap the share button
    UI->>VM: onShareClicked()
    VM-->>UI: manual share event
    UI->>Sys: start the chooser
    Sys-->>User: share sheet
```

### 3.5 State Management
- `mShareText` (two-way binding) and `mIsImageType` are the source of truth. Each change creates a new Intent.
- `mManualShareEvent` and `mExitEvent` are one-time events, but they use normal `LiveData`. A recreated Activity receives the last value again.
- The Activity gives the `ShareActionProvider` to the ViewModel when the menu is created.

### 3.6 Data Design

| Content | MIME type | Extra |
| :--- | :--- | :--- |
| Text | `text/plain` | `EXTRA_TEXT` |
| Image | `image/*` | `EXTRA_STREAM` with a content URI and `FLAG_GRANT_READ_URI_PERMISSION` |

- The sample image is saved as `images/share_sample.jpg` in the cache folder. It is replaced each time.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoShareProvideAct`**: Handles the chips and the menu, and starts the chooser.
- **`ShareViewModel`**: Keeps the text and the type, prepares the image, and updates the Intent.
- **`GetShareIntentUseCase`**: Creates the `ACTION_SEND` Intent.
- **`ShareContent`**: Immutable model for text or an image URI.

### 4.2 Android APIs Used
- `Intent.ACTION_SEND` and `Intent.createChooser()`
- `androidx.appcompat.widget.ShareActionProvider`
- `FileProvider.getUriForFile()`
- `ChipGroup` and Data Binding

### 4.3 Permissions & Configuration
- No permissions are needed.
- The demo uses the `FileProvider` of the app with the authority `com.adam.app.demoset.filemanager.provider`. The folder `images/` in the cache is listed in `provider_paths.xml`.
- The menu `action_menu_share.xml` sets `ShareActionProvider` as `actionProviderClass`.
- The manifest has no `<queries>` element.

### 4.4 Lifecycle Handling
- The ViewModel observes its own `LiveData` with `observeForever()`, and removes the observers in `onCleared()`.
- After a configuration change, the new menu gives a new `ShareActionProvider` to the ViewModel, which sets the current Intent again.

### 4.5 Error Handling
- If the image cannot be saved, the error is logged and the text is shared instead.
- The share button does nothing if `resolveActivity()` finds no app. The user sees no message.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Change the text and tap the share button.
2. Select the image chip.
3. Share the image with another app.
4. Tap the share icon in the action bar.
5. Select Exit in the menu.

### 5.2 Expected Results
1. The share sheet opens, and the selected app receives the new text.
2. The preview shows the sample image.
3. The other app can read the image.
4. A list of apps opens, and the selected app receives the same content.
5. The screen closes.

### 5.3 Known Limitations
- On API 30 and later, the app can see only some of the installed apps, because `<queries>` is missing. The share button can do nothing, and the list in the action bar can be empty.
- The sample image is written on the main thread, also after each change of the text while the image chip is selected.
- `ShareActionProvider` is an older API. Android recommends the share sheet.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [ShareActionProvider](https://developer.android.com/reference/androidx/appcompat/widget/ShareActionProvider)
- [Package Visibility](https://developer.android.com/training/package-visibility)
