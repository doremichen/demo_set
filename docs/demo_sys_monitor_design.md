| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-003 |
| **Title** | System Monitor Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# System Monitor Demo Design Document

This document outlines the architecture, design, and implementation details for the **System Monitor Demo** module (`com.adam.app.demoset.sysmonitor`) in DemoApp. It showcases real-time CPU, memory, and system diagnostics collection.

---

## 1. Overview

### 1.1 Purpose
The System Monitor Demo provides insight into device resource utilization, including CPU load, RAM usage, and running process statistics.

### 1.2 Scope
- CPU usage tracking via `/proc/stat`.
- Memory usage calculation via `ActivityManager.MemoryInfo`.
- Periodic polling service / coroutine ticker.
- MVVM presentation with dynamic charts/lists.

### 1.3 Learning Objectives
- Learn how to read system diagnostic metrics on Android.
- Implement periodic background monitoring safely.

### 1.4 References
- [ActivityManager.MemoryInfo Documentation](https://developer.android.com/reference/android/app/ActivityManager.MemoryInfo)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Display real-time CPU usage percentage.
- **FR-02**: Display total, available, and used RAM.
- **FR-03**: Refresh statistics periodically (every 2 seconds).

### 2.2 Non-Functional Requirements
- **NFR-01**: Lightweight polling to prevent excessive battery drain.

### 2.3 Use Cases
- **UC-01**: Start Monitoring - begins periodic polling of system stats.

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `SysMonitorActivity` & ViewModel.
- **Framework/Data**: System metric collectors using `ActivityManager` and file stream readers.

### 3.2 Architecture
```mermaid
graph TD
    UI["SysMonitorActivity"] --> VM["SysMonitorViewModel"]
    VM --> Repo["SystemStatsRepository"]
    Repo --> AM["ActivityManager"]
    Repo --> Proc["Proc Stat Parser"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class SysMonitorActivity {
        -SysMonitorViewModel mViewModel
    }
    class SysMonitorViewModel {
        -MutableLiveData mSystemStats
        +startMonitoring()
    }
    class SystemStatsRepository {
        +getMemoryInfo() MemoryInfo
        +getCpuUsage() float
    }

    SysMonitorActivity --> SysMonitorViewModel : observes
    SysMonitorViewModel --> SystemStatsRepository : queries
```

### 3.4 Interaction Design
Timer ticks every 2s -> Repository queries system APIs -> ViewModel updates LiveData -> UI redraws gauges.

### 3.5 State Design
- Monitoring active vs. stopped.

### 3.6 Data Design
- `SystemStats` model holding RAM and CPU metrics.

---

## 4. Implementation

### 4.1 Key Components
- `SysMonitorActivity`, `SysMonitorViewModel`, `SystemStatsRepository`.

### 4.2 Android APIs Used
- `ActivityManager`, `Runtime`.

### 4.3 Permissions & Configuration
- None required for standard memory info.

### 4.4 Lifecycle Management
- Start monitoring on `onResume`, stop on `onPause`.

### 4.5 Error Handling
- Handle security/IO exceptions gracefully when reading `/proc`.

---

## 5. Verification
- Verify memory and CPU figures update periodically on screen.

## 6. References
- [Android Performance Monitoring](https://developer.android.com/topic/performance)
