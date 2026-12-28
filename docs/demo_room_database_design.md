| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-STO-003 |
| **Title** | Room Database Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# Room Database Demo Design Document

This document outlines the architecture, design, and implementation details for the **Room Database Demo** module (`com.adam.app.demoset.database.room`) in DemoApp.

---

## 1. Overview
Demonstrates modern SQLite database abstraction using Jetpack Room (`RoomDatabase`, `Dao`, `Entity`).

---

## 2. Requirements
- **FR-01**: Perform reactive CRUD operations using Room DAOs and Kotlin flows/LiveData.

---

## 3. Design
```mermaid
graph TD
    UI["DemoRoomAct"] --> VM["NoteViewModel"]
    VM --> Repo["NoteRepository"]
    Repo --> Dao["NoteDao"]
    Dao --> DB["NoteRoomDatabase"]
```

```mermaid
classDiagram
    class DemoRoomAct
    class NoteViewModel
    class NoteRepository
    class NoteDao
    class NoteRoomDatabase
    DemoRoomAct --> NoteViewModel
    NoteViewModel --> NoteRepository
    NoteRepository --> NoteDao
    NoteDao --> NoteRoomDatabase
```

---

## 4. Implementation
- Uses Room annotations (`@Entity`, `@Dao`, `@Database`).

---

## 5. Verification
- Verify entity persistence and reactive UI updates.

---

## 6. References
- [Save data in a local database using Room](https://developer.android.com/training/data-storage/room)
