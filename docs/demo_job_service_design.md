| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-005 |
| **Title** | Job Service Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Job Service Demo Design Document

This document outlines the architecture, design, and implementation details for the **Job Service Demo** module (`com.adam.app.demoset.jobService`) in DemoApp. It runs the same simulated data transfer in two ways, a legacy foreground service and a modern `JobScheduler` job, so they can be compared.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how background data transfer moved from foreground services to jobs managed by the system.

### 1.2 Scope
- Legacy mode: a foreground service of type `dataSync` with a notification.
- Modern mode: a `JobService` scheduled as a user-initiated or a deferred job.
- Job constraints: network type, charging, and device idle.
- Progress and status sent to the UI by broadcast.
- Out of scope: real network transfer. Both modes only simulate progress.

### 1.3 Learning Objectives
- Compare a foreground service with `JobScheduler`.
- Understand user-initiated jobs (API 34+) and deferred jobs.
- Learn how constraints control when a job runs.

### 1.4 References
- [JobScheduler Documentation](https://developer.android.com/reference/android/app/job/JobScheduler)
- [User-Initiated Data Transfer](https://developer.android.com/develop/background-work/background-tasks/uidt)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Switch between legacy and modern mode. Modern mode is the default.
- **FR-02**: In modern mode, choose a user-initiated or a deferred job.
- **FR-03**: In modern mode, set the network, charging, and idle constraints.
- **FR-04**: Disable the idle constraint for user-initiated jobs, because the system does not allow it.
- **FR-05**: Start and stop the task.
- **FR-06**: Show the progress and the status of the task.

### 2.2 Non-Functional Requirements
- **NFR-01**: The simulated transfer must run off the main thread.
- **NFR-02**: Dependency Injection via Hilt.
- **NFR-03**: Reactive state management via `LiveData` and Data Binding.

### 2.3 Use Cases
- **UC-01**: Start Transfer (`ManageDataTransferUseCase.executeStart()`) - starts the service or schedules the job.
- **UC-02**: Stop Transfer (`ManageDataTransferUseCase.executeStop()`) - stops the service and cancels the job.

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoJobSvrAct` and `DemoJobSvrViewModel`.
- **Domain**: `ManageDataTransferUseCase` calls the Android APIs directly. There is no repository layer.
- **Services**: `LegacyDataTransferService` and `ModernDataTransferJobService` run the simulation with the shared `ThreadHelper`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoJobSvrAct"] --> VM["DemoJobSvrViewModel"]
    VM --> UC["ManageDataTransferUseCase"]
    UC -->|legacy mode| FGS["LegacyDataTransferService"]
    UC -->|modern mode| Sch["JobScheduler"]
    Sch --> JS["ModernDataTransferJobService"]
    FGS --> TH["ThreadHelper"]
    JS --> TH
    FGS -->|broadcast| UI
    JS -->|broadcast| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoJobSvrAct {
        -DemoJobSvrViewModel mViewModel
        -TransferReceiver mReceiver
        -initViews()
    }
    class TransferReceiver {
        -WeakReference mViewModelRef
        +onReceive(Context context, Intent intent)
    }
    class DemoJobSvrViewModel {
        -ManageDataTransferUseCase mUseCase
        -MutableLiveData mIsModernMode
        -MutableLiveData mIsUserInitiated
        -MutableLiveData mNetworkTypeId
        -MutableLiveData mIsChargingRequired
        -MutableLiveData mIsIdleRequired
        -MutableLiveData mProgress
        -MutableLiveData mStatusText
        +startTask()
        +stopTask()
        +setModernMode(boolean modern)
        +setUserInitiated(boolean userInitiated)
        +updateProgress(int progress)
        +updateStatus(String status)
    }
    class ManageDataTransferUseCase {
        -Application mContext
        +executeStart(boolean isModern, boolean isUserInitiated, int networkType, boolean charging, boolean idle)
        +executeStop()
    }
    class LegacyDataTransferService {
        -ThreadHelper mThreadHelper
        +onStartCommand(Intent intent, int flags, int startId) int
        -startSimulation()
    }
    class ModernDataTransferJobService {
        -ThreadHelper mThreadHelper
        +onStartJob(JobParameters params) boolean
        +onStopJob(JobParameters params) boolean
    }

    DemoJobSvrAct --> DemoJobSvrViewModel : binds to layout
    DemoJobSvrAct --> TransferReceiver : registers
    TransferReceiver --> DemoJobSvrViewModel : updates progress
    DemoJobSvrViewModel --> ManageDataTransferUseCase : uses
    ManageDataTransferUseCase --> LegacyDataTransferService : starts
    ManageDataTransferUseCase --> ModernDataTransferJobService : schedules
    LegacyDataTransferService --> TransferReceiver : broadcasts
    ModernDataTransferJobService --> TransferReceiver : broadcasts
```

### 3.4 Interaction Design
1. **Configure**: The user selects the mode, and in modern mode also the job type and constraints.
2. **Start**: `startTask()` passes the settings to `ManageDataTransferUseCase.executeStart()`.
3. **Run**: Legacy mode starts the foreground service at once. Modern mode schedules a job, which runs when its constraints are met.
4. **Progress**: The running service sends progress broadcasts. `TransferReceiver` updates the ViewModel.
5. **Finish**: The legacy service stops itself. The job service calls `jobFinished()`.
6. **Stop**: `stopTask()` stops the service, cancels the job, and resets the progress.

### 3.5 State Design

| State | Status text |
| :--- | :--- |
| Idle | `Status: Idle` |
| Waiting (deferred job only) | `Status: Waiting for constraints...` |
| Running | `Legacy Running...` or `Modern Running...` |
| Finished | `Legacy Success` or `Modern Success` |
| Cancelled | `Status: Cancelled` |

### 3.6 Data Design
- Settings, progress, and status are kept in memory by `DemoJobSvrViewModel`. Nothing is persisted.
- The broadcast `ACTION_TRANSFER_UPDATE` carries `KEY_PROGRESS` and `KEY_STATUS`.

---

## 4. Implementation

### 4.1 Key Components
- **`ManageDataTransferUseCase`**: Builds the `JobInfo`, and starts or stops both modes.
- **`LegacyDataTransferService`**: Foreground service with progress steps of 10% every second.
- **`ModernDataTransferJobService`**: Job service with progress steps of 5% every 0.8 seconds.
- **`DemoJobSvrViewModel`**: Holds the settings, progress, and status.
- **`DemoJobSvrAct`**: Hosts Data Binding and the progress receiver.

### 4.2 Android APIs Used
- `android.app.job.JobScheduler`, `JobInfo.Builder`, `JobService`
- `JobInfo.Builder.setUserInitiated()` (API 34+) and `setEstimatedNetworkBytes()` (used on API 35+)
- `Context.startForegroundService()` and `Service.startForeground()`
- `android.content.BroadcastReceiver`

### 4.3 Permissions & Configuration
- `android.permission.RUN_USER_INITIATED_JOBS` for user-initiated jobs.
- `android.permission.FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_DATA_SYNC` for the legacy service.
- `ModernDataTransferJobService` is protected by `android.permission.BIND_JOB_SERVICE`.
- Both services are not exported.

### 4.4 Lifecycle Management
- The progress receiver is registered in `onStart()` and unregistered in `onStop()`.
- The transfer continues when the screen is closed.
- The legacy service returns `START_NOT_STICKY`.
- `onStopJob()` returns true, so the system reschedules a job that it stopped.

### 4.5 Error Handling
- If scheduling fails, a toast is shown.
- If a job fails or is interrupted, `jobFinished()` asks for a reschedule.

---

## 5. Verification

### 5.1 Test Scenarios
- Run legacy mode until it finishes.
- Run a user-initiated job and a deferred job until they finish.
- Schedule a deferred job that needs charging while the device is unplugged, and then plug it in.
- Stop a running task in each mode.
- The module has no automated tests yet. `ThreadHelper` is covered by `ThreadHelperTest`.

### 5.2 Expected Results
- Progress reaches 100% and the status shows success.
- The deferred job waits until its constraints are met.
- Stopping resets the progress and shows the cancelled status.

### 5.3 Known Limitations
- Below API 34, a user-initiated job runs as a normal job.
- Constraints apply only to modern mode.
- Progress sent while the screen is stopped is not shown.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [JobService Reference](https://developer.android.com/reference/android/app/job/JobService)
- [Foreground Services](https://developer.android.com/develop/background-work/services/fgs)
