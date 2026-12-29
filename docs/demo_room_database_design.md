| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-STO-003 |
| **Title** | Room Database Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# Room Database Demo Design Document

This document outlines the architecture, design, and implementation details for the **Room Database Demo** module (`com.adam.app.demoset.database.room`) in DemoApp. The dialogs (`database.dialog`), the touch listener (`database.common`), and the layouts are shared with the [Database ContentProvider demo](demo_database_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates the same note list as the ContentProvider demo, but with the Room library instead of handwritten SQLite code.

### 1.2 Scope
- Add, show, update, and delete notes.
- Observe the notes with `LiveData` from Room.
- Out of scope: relations between tables, migrations, and Kotlin Flow.

### 1.3 Learning Objectives
- Define an `@Entity`, a `@Dao`, and a `@Database`.
- Let Room update the UI through `LiveData`.
- Run write operations on a background thread.
- Compare Room with a `ContentProvider` and `SQLiteOpenHelper`.

### 1.4 References
- [Room](https://developer.android.com/training/data-storage/room)
- [Access Data Using DAOs](https://developer.android.com/training/data-storage/room/accessing-data)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Show all notes in three columns, or an empty text if there are none.
- **FR-02**: Add a note with the floating button and a dialog.
- **FR-03**: Open a menu with Update and Delete after a long press of 2 seconds, with a vibration.
- **FR-04**: Reject an empty note and show a message.
- **FR-05**: Refresh the list after each change.
- **FR-06**: Close the screen from the menu.

### 2.2 Non-Functional Requirements
- **NFR-01**: Do not read or write the database on the main thread.
- **NFR-02**: Run write operations one after another, in the order of the calls.
- **NFR-03**: Use one database instance for the whole app.

### 2.3 Use Cases
- **UC-01**: Show Notes (`NoteRepository`)
- **UC-02**: Add Note (`NoteViewModel`)
- **UC-03**: Update Note (`NoteViewModel`)
- **UC-04**: Delete Note (`NoteViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoRoomAct`, `NoteViewModel`, `NoteListAdapter`, and the shared note dialogs.
- **Data**: `NoteRepository` uses `NoteDao`. `NoteRoomDatabase` creates the database and the DAO.
- Room creates the code of the DAO at build time, so there is no SQL for insert, update, or delete.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoRoomAct"] --> VM["NoteViewModel"]
    VM --> Repo["NoteRepository"]
    Repo -->|single background thread| Dao["NoteDao"]
    DB["NoteRoomDatabase"] -->|provides| Dao
    Dao --> SQLite["SQLite file"]
    Dao -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoRoomAct {
        -NoteListAdapter mAdapter
        -MyTouchItemListener mTouchListener
        -List mAllNotes
        -NoteViewModel mViewModel
        -showAddNoteDlg()
        -showOptionDlg(int position)
        -showUpdateDlg(int position)
        -deleteNote(int position)
    }
    class NoteViewModel {
        -NoteRepository mRepository
        -LiveData mAllNotes
        +getAllNotes() LiveData
        +insert(Note note)
        +update(Note[] notes)
        +delete(Note[] notes)
    }
    class NoteRepository {
        -ExecutorService mDbService$
        -NoteDao mNoteDao
        +loadAllNotes() LiveData
        +insert(Note note)
        +update(Note[] notes)
        +delete(Note[] notes)
    }
    class NoteDao {
        <<interface>>
        +insertNote(Note note)
        +loadAllNotes() LiveData
        +updateNotes(Note[] notes)
        +deleteNotes(Note[] notes)
    }
    class NoteRoomDatabase {
        <<abstract>>
        +getDatabase(Context ctx)$ NoteRoomDatabase
        +getNoteDao()* NoteDao
    }
    class Note {
        -int mId
        -String mTimeStamp
        -String mNote
    }
    DemoRoomAct --> NoteViewModel : observes
    NoteViewModel --> NoteRepository : delegates
    NoteRepository --> NoteDao : reads and writes
    NoteRepository ..> NoteRoomDatabase : gets the DAO
    NoteRoomDatabase ..> NoteDao : provides
    NoteDao ..> Note : maps rows
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoRoomAct
    participant VM as NoteViewModel
    participant Repo as NoteRepository
    participant Dao as NoteDao
    User->>UI: enter a note and save
    UI->>VM: insert(note)
    VM->>Repo: insert(note)
    Repo->>Dao: insertNote() on the background thread
    Dao->>Dao: write the row
    Dao-->>UI: Room queries again and updates LiveData
    UI->>UI: show the new list
```

### 3.5 State Management
- The database is the source of truth. Room runs the query again when the table changes, and publishes the new list.
- The Activity keeps the last list in `mAllNotes`, to find the note for a position.

### 3.6 Data Design
- **Database**: `NoteRoomDatabase`, version 1. The schema is not exported. **Table**: `Adam_note_table`.

| Column | Type | Meaning |
| :--- | :--- | :--- |
| `mId` | `INTEGER` | Primary key, created automatically |
| `time_stamp` | `TEXT` | Time of the last change, `yyyy-MM-dd HH:mm:ss` |
| `note` | `TEXT` | Content |

- This database is separate from the one of the ContentProvider demo.

---

## 4. Implementation Details

### 4.1 Key Components
- **`NoteRoomDatabase`**: Creates the database once and keeps it in a static field.
- **`NoteDao`**: Defines one query and three write methods.
- **`NoteRepository`**: Runs the write methods on a single-thread executor.
- **`NoteListAdapter`**: Shows the notes in a grid.
- **`MyTouchItemListener`**: Shared class. Detects the long press with a timer thread.

### 4.2 Android APIs Used
- Room: `@Entity`, `@Dao`, `@Database`, and `RoomDatabase.Callback`
- `LiveData` and `AndroidViewModel`
- `RecyclerView` with `GridLayoutManager`
- `Vibrator`, with a separate call before API 26

### 4.3 Permissions & Configuration
- `VIBRATE` is declared in the manifest.
- The Room compiler runs with KSP.
- The Activity uses the theme `Theme.DemoSet.NoActionBar` with its own toolbar, and is exported.

### 4.4 Lifecycle Handling
- The Activity observes the `LiveData` of Room, so there is no observer to register or unregister by hand.
- `onDestroy()` stops the timer thread of the touch listener, and waits up to 3 seconds for it.
- The database and the executor stay open for the whole life of the app process.

### 4.5 Error Handling
- Invalid positions are ignored. An update without data shows a toast.
- A time that cannot be read is shown as an empty text.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen for the first time.
2. Add several notes.
3. Save an empty note.
4. Press a note for 2 seconds, choose Update, and enter a new text.
5. Press a note for 2 seconds, and choose Delete.
6. Close the app and open the screen again.

### 5.2 Expected Results
1. The empty text is shown.
2. The notes appear in three columns.
3. A message is shown, and the dialog stays open.
4. The note and its time change.
5. The note disappears.
6. The notes are still there.

### 5.3 Known Limitations
- The menu also opens after a short tap, 2 seconds later. The list cannot be scrolled by touching a note.
- There is no migration, so a new database version needs one before it can be released.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Migrate Your Room Database](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- Related demo: [demo_database_design.md](demo_database_design.md)
