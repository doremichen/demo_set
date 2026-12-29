| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-002 |
| **Title** | Database ContentProvider Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# Database ContentProvider Demo Design Document

This document outlines the architecture, design, and implementation details for the **Database ContentProvider Demo** module (`com.adam.app.demoset.database.contentprovider`) in DemoApp. The dialogs (`database.dialog`), the touch listener (`database.common`), and the layouts are shared with the [Room Database demo](demo_room_database_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to store notes in SQLite and give access to them through a `ContentProvider`.

### 1.2 Scope
- Add, show, update, and delete notes.
- Access the data only through a `ContentResolver`, also inside the app.
- Update the list automatically when the data changes.
- Protect the provider with a read and a write permission.
- Out of scope: a client app that uses the provider, and searching notes on the screen.

### 1.3 Learning Objectives
- Implement all methods of a `ContentProvider`.
- Match URIs for a table and for one row with `UriMatcher`.
- Notify observers about changes with `notifyChange()` and `ContentObserver`.
- Create a database with `SQLiteOpenHelper`.

### 1.4 References
- [Content Providers](https://developer.android.com/guide/topics/providers/content-providers)
- [Save Data Using SQLite](https://developer.android.com/training/data-storage/sqlite)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show all notes with their time, or an empty text if there are none.
- **FR-02**: Add a note with the floating button and a dialog.
- **FR-03**: Open a menu with Update and Delete after a long press of 2 seconds, with a vibration.
- **FR-04**: Reject an empty note and show a message.
- **FR-05**: Refresh the list after each change.
- **FR-06**: Close the screen from the menu.

### 2.2 Non-Functional Requirements
- **NFR-01**: Other apps need a permission to read or write the notes.
- **NFR-02**: Pass values as selection arguments, not inside the SQL text.
- **NFR-03**: Unregister the observer when the ViewModel is cleared.

### 2.3 Use Cases
- **UC-01**: Show Notes (`NoteRepository`)
- **UC-02**: Add Note (`NoteViewModel`)
- **UC-03**: Update Note (`NoteViewModel`)
- **UC-04**: Delete Note (`NoteViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoDatabaseAct`, `NoteViewModel`, `UIListAdapter`, and the note dialogs.
- **Data**: `NoteRepository` publishes the notes. `DBController` builds the calls to the `ContentResolver`. `MyDBProvider` works with SQLite.
- `NoteDialog` is an abstract class (Template Method). `CreateNoteDialog` and `UpdateNoteDialog` give the title and the button text.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoDatabaseAct"] --> VM["NoteViewModel"]
    VM --> Repo["NoteRepository"]
    Repo --> Ctrl["DBController"]
    Ctrl --> Resolver["ContentResolver"]
    Resolver --> Provider["MyDBProvider"]
    Provider --> DB["SQLite: Adam"]
    Provider -->|notifyChange| Observer["ContentObserver"]
    Observer --> Repo
    Repo -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoDatabaseAct {
        -ArrayList mNotes
        -UIListAdapter mAdapter
        -MyTouchItemListener mTouchListener
        -NoteViewModel mViewModel
        -showAddNoteDlg()
        -showOptionDlg(int position)
        -showUpdateDlg(int position)
        -deleteNote(int position)
    }
    class NoteViewModel {
        -NoteRepository mRepository
        +getNotes() LiveData
        +addNote(String content)
        +updateNote(String id, String content)
        +deleteNote(String id)
    }
    class NoteRepository {
        -MutableLiveData mNotes
        -ContentObserver mObserver
        +refreshNotes()
        +unregisterObserver()
    }
    class DBController {
        <<enumeration>>
        INSTANCE
        -ContentResolver mResolver
        +addNote(String content) Uri
        +updateNote(String id, String content) int
        +queryNote(String note) Cursor
        +deleteNote(String id) int
    }
    class MyDBProvider {
        +Uri MYTABLE_URI$
        -SQLiteDatabase mWriteDatabase
        -SQLiteDatabase mReadDatabase
        +query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) Cursor
        +insert(Uri uri, ContentValues values) Uri
        +update(Uri uri, ContentValues values, String selection, String[] selectionArgs) int
        +delete(Uri uri, String selection, String[] selectionArgs) int
        +getType(Uri uri) String
    }
    class MyDBHelper {
        +onCreate(SQLiteDatabase db)
        +onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion)
    }
    class Note {
        -String mId
        -String mTimeStamp
        -String mNote
    }
    class NoteDialog {
        <<abstract>>
        +registerListener(OnDlgCallBack listener)
        +create() AlertDialog
        #onDlgTitle()* String
        #onDlgRightButton()* String
    }
    class MyTouchItemListener {
        +setonItemClickListener(onItemClickListener listener)
        +release()
    }
    DemoDatabaseAct --> NoteViewModel : observes
    DemoDatabaseAct --> MyTouchItemListener : gets long presses
    DemoDatabaseAct ..> NoteDialog : shows
    NoteViewModel --> NoteRepository : delegates
    NoteRepository ..> DBController : calls
    NoteRepository ..> Note : creates from the cursor
    DBController ..> MyDBProvider : calls through ContentResolver
    MyDBProvider ..> MyDBHelper : opens the database
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoDatabaseAct
    participant Repo as NoteRepository
    participant Ctrl as DBController
    participant Provider as MyDBProvider
    User->>UI: enter a note and save
    UI->>Repo: addNote() through the ViewModel
    Repo->>Ctrl: addNote()
    Ctrl->>Provider: insert()
    Provider->>Provider: write to SQLite
    Provider->>Repo: notifyChange(): onChange()
    Repo->>Ctrl: queryNote("")
    Ctrl->>Provider: query()
    Provider-->>Repo: cursor
    Repo->>UI: new list with LiveData
```

### 3.5 State Management
- SQLite is the source of truth. The Repository never changes its list directly. It reads all notes again after each change.
- Changes from other apps are shown too, because the observer listens to the URI of the table.

### 3.6 Data Design
- **Database**: `Adam`, version 1. **Table**: `NoteTable`.

| Column | Type | Meaning |
| :--- | :--- | :--- |
| `_id` | `INTEGER` | Primary key, created automatically |
| `timestamp` | `DATETIME` | Time of the last change, `yyyy-MM-dd HH:mm:ss` |
| `note` | `TEXT` | Content |

- **URI**: `content://com.adam.app.demoset.provider.MyNote/NoteTable`, or with `/<id>` for one note.
- An upgrade deletes the table and creates it again.

---

## 4. Implementation Details

### 4.1 Key Components
- **`MyDBProvider`**: Handles both URI types. It opens the database in `onCreate()`.
- **`DBController`**: Singleton enum that wraps the `ContentResolver` calls.
- **`NoteRepository`**: Registers the `ContentObserver` and converts the cursor to `Note` objects.
- **`UIListAdapter`**: Shows the notes, and formats the time without seconds.
- **`MyTouchItemListener`**: Detects the long press with a timer thread.

### 4.2 Android APIs Used
- `ContentProvider`, `ContentResolver`, `UriMatcher`, and `ContentObserver`
- `SQLiteOpenHelper` and `SQLiteQueryBuilder`
- `RecyclerView.OnItemTouchListener`
- `DateTimeFormatter` and `VibrationEffect` (both API 26+)

### 4.3 Permissions & Configuration
- The provider is exported. Other apps need `com.adam.app.database.READ_DB` or `com.adam.app.database.WRITE_DB`.
- Both permissions have the level `normal`, so any app that asks for them gets them at installation.
- `VIBRATE` is declared in the manifest.
- The Activity uses the theme `Theme.DemoSet.NoActionBar` with its own toolbar, and is exported.

### 4.4 Lifecycle Handling
- The system creates the provider when the app process starts, before any screen is shown.
- `onCleared()` unregisters the observer.
- `onDestroy()` stops the timer thread of the touch listener, and waits up to 3 seconds for it.

### 4.5 Error Handling
- The provider throws `IllegalArgumentException` for an unknown URI.
- `DBController` throws `IllegalArgumentException` if no resolver is set.
- A time that cannot be read is shown as "unknown".

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on API 26 or later:
1. Open the screen for the first time.
2. Add a note.
3. Save an empty note.
4. Press a note for 2 seconds, choose Update, and enter a new text.
5. Press a note for 2 seconds, and choose Delete.
6. Close the app and open the screen again.

### 5.2 Expected Results
1. The empty text is shown.
2. The note appears with the current time.
3. A message is shown, and the dialog stays open.
4. The note and its time change.
5. The note disappears.
6. The notes are still there.

### 5.3 Known Limitations
- The screen works only on API 26 and later, but the app supports API 24.
- The menu also opens after a short tap, 2 seconds later. The list cannot be scrolled by touching a note.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Create a Content Provider](https://developer.android.com/guide/topics/providers/content-provider-creating)
- [ContentObserver](https://developer.android.com/reference/android/database/ContentObserver)
- Related demo: [demo_room_database_design.md](demo_room_database_design.md)
