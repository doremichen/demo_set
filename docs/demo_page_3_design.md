| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-009 |
| **Title** | Paging 3 Lab Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Paging 3 Lab Demo Design Document

This document outlines the architecture, design, and implementation details for the **Paging 3 Lab Demo** module (`com.adam.app.demoset.page3`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to load a long list page by page with the Paging 3 library.

### 1.2 Scope
- Create user data in memory, with a delay of 2 seconds for each page.
- Load more pages while the user scrolls.
- Refresh the list, and show a progress bar while refreshing.
- Out of scope: network requests, a database, `RemoteMediator`, and retry.

### 1.3 Learning Objectives
- Write a `PagingSource` with previous and next keys.
- Create a `Pager` and keep its data with `cachedIn()`.
- Show the data with a `PagingDataAdapter`.
- Observe the load state.

### 1.4 References
- [Paging 3 Overview](https://developer.android.com/topic/libraries/architecture/paging/v3-overview)
- [Load and Display Paged Data](https://developer.android.com/topic/libraries/architecture/paging/v3-paged-data)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Load the first page of 20 users when the screen opens.
- **FR-02**: Load the next page automatically before the user reaches the end.
- **FR-03**: Show the name and the detail of each user.
- **FR-04**: Reload the list with the refresh button.
- **FR-05**: Show a progress bar during the first load and a refresh.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the loaded pages across configuration changes.
- **NFR-02**: Update only the changed list items (`DiffUtil`).
- **NFR-03**: Do not block the main thread while loading.

### 2.3 Use Cases
- **UC-01**: Load Users (`PagingLabViewModel`, `UserPagingSource`)
- **UC-02**: Refresh Users (`UserPagingAdapter`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `PagingLabActivity`, `PagingLabViewModel`, and `UserPagingAdapter`.
- **Data**: `UserPagingSource` creates the pages. There is no Repository.
- The adapter does not know the source. The ViewModel creates the `Pager`, and the Activity passes its data to the adapter.

### 3.2 Architecture
```mermaid
graph TD
    UI["PagingLabActivity"] --> VM["PagingLabViewModel"]
    VM --> Pager["Pager"]
    Pager -->|load| Source["UserPagingSource"]
    VM -->|Flow of PagingData| UI
    UI -->|submitData, refresh| Adapter["UserPagingAdapter"]
    Adapter -->|loadStateFlow| UI
    Adapter --> List["RecyclerView"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class PagingLabActivity {
        -ActivityPagingLabBinding _binding
        -PagingLabViewModel _viewModel
        -UserPagingAdapter _pagingAdapter
        #onCreate(Bundle savedInstanceState)
    }
    class PagingLabViewModel {
        +Flow userFlow
    }
    class UserPagingSource {
        +load(LoadParams params) LoadResult
        +getRefreshKey(PagingState state) Integer
    }
    class UserPagingAdapter {
        +onCreateViewHolder(ViewGroup p0, int p1) UserViewHolder
        +onBindViewHolder(UserViewHolder p0, int p1)
    }
    class UserViewHolder {
        +bind(User user)
    }
    class UserDiffCallback {
        <<object>>
        +areItemsTheSame(User p0, User p1) boolean
        +areContentsTheSame(User p0, User p1) boolean
    }
    class User {
        <<data>>
        +int id
        +String name
        +String detail
    }
    PagingLabActivity --> PagingLabViewModel : collects userFlow
    PagingLabActivity --> UserPagingAdapter : submits data
    PagingLabViewModel ..> UserPagingSource : creates in the Pager
    UserPagingAdapter *-- UserViewHolder : creates
    UserPagingAdapter --> UserDiffCallback : compares items
    UserPagingSource ..> User : creates
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant UI as PagingLabActivity
    participant Pager as Pager
    participant Source as UserPagingSource
    participant Adapter as UserPagingAdapter
    UI->>Pager: collect userFlow
    Pager->>Source: load(page 1)
    Adapter->>UI: refresh is Loading: show the progress bar
    Source-->>Pager: 20 users after 2 seconds
    Pager->>UI: PagingData
    UI->>Adapter: submitData()
    User->>Adapter: scroll down
    Adapter->>Pager: near the end
    Pager->>Source: load(page 2)
    Source-->>Adapter: 20 more users
    User->>UI: tap refresh
    UI->>Adapter: refresh()
```

### 3.5 State Management
- `userFlow` is cached in `viewModelScope`, so a new Activity gets the loaded pages without a new load.
- The progress bar follows `loadState.source.refresh`. The load state of the next page is not shown.

### 3.6 Data Design
- **Key**: the page number, starting at 1. The previous key of page 1 is null.
- **Page size**: 20, also for the first load (`initialLoadSize`). Placeholders are off.
- **Refresh key**: `getRefreshKey()` returns the page that is closest to the current position, so a refresh does not jump to the top.
- The source always returns a next key, so the list has no end.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`PagingLabActivity`**: Collects the data and the load state in two coroutines.
- **`PagingLabViewModel`**: Creates the `Pager`.
- **`UserPagingSource`**: Creates the users. The package is `controller`.
- **`UserPagingAdapter`**: Shows a user with Data Binding (`item_user_row.xml`).
- **`User`**: The data class of one row.

### 4.2 Android APIs Used
- Paging 3: `Pager`, `PagingConfig`, `PagingSource`, `PagingDataAdapter`, `cachedIn()`, `loadStateFlow`
- `RecyclerView` and `DiffUtil`
- Kotlin coroutines and `repeatOnLifecycle()`

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is not exported.

### 4.4 Lifecycle Handling
- Both Flows are collected only while the screen is at least started.
- `collectLatest` cancels the old `submitData()` call when new paging data arrives.

### 4.5 Error Handling
- `load()` catches exceptions and returns `LoadResult.Error`. The screen does not show this error and offers no retry.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen.
2. Scroll down through several pages.
3. Change the system theme.
4. Tap refresh.

### 5.2 Expected Results
1. The progress bar is shown for about 2 seconds, then the first users appear.
2. New users are added without a tap.
3. The loaded users are still shown, without a new wait.
4. The progress bar is shown, and the list is loaded again near the current position.

### 5.3 Known Limitations
- The first user is "User 2", because the ID calculation starts one too high.
- There is no loading indicator at the end of the list.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Manage and Present Loading States](https://developer.android.com/topic/libraries/architecture/paging/load-state)
- [PagingSource](https://developer.android.com/reference/kotlin/androidx/paging/PagingSource)
