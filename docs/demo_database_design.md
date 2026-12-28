| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-STO-002 |
| **Title** | Database ContentProvider Demo Design Document |
| **Category** | Storage |
| **Status** | Approved |

# Database ContentProvider Demo Design Document

This document outlines the architecture, design, and implementation details for the **Database ContentProvider Demo** module (`com.adam.app.demoset.database.contentprovider`) in DemoApp.

---

## 1. Overview
Demonstrates SQLite database access exposed via Android `ContentProvider`.

---

## 2. Requirements
- **FR-01**: Perform CRUD operations on SQLite data via `ContentResolver` and `ContentProvider`.

---

## 3. Design
```mermaid
graph TD
    UI["DemoDatabaseAct"] --> VM["NoteViewModel"]
    VM --> Repo["NoteRepository"]
    Repo --> Resolver["ContentResolver"]
    Resolver --> Provider["MyDBProvider"]
```

```mermaid
classDiagram
    class DemoDatabaseAct
    class NoteViewModel
    class NoteRepository
    class MyDBProvider
    DemoDatabaseAct --> NoteViewModel
    NoteViewModel --> NoteRepository
    NoteRepository --> MyDBProvider
```

---

## 4. Implementation
- Uses SQLiteOpenHelper, ContentProvider contract, and ContentResolver.

---

## 5. Verification
- Verify database records insert, update, query, and delete correctly.

---

## 6. References
- [Content Providers Guide](https://developer.android.com/guide/topics/providers/content-providers)
