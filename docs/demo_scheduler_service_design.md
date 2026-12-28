| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-007 |
| **Title** | Scheduler Service Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Scheduler Service Demo Design Document

This document outlines the architecture, design, and implementation details for the **Scheduler Service Demo** module (`com.adam.app.demoset.scheduler`) in DemoApp. It runs a periodic task with the Java `ScheduledExecutorService` and posts a notification each time the task runs. Despite the name, it does not use an Android `Service`.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to run a periodic task on a background thread inside the app process, and how to report each run to the UI.

### 1.2 Scope
- Periodic execution with `ScheduledExecutorService.scheduleWithFixedDelay()`.
- Interval selected by the user in seconds.
- Elapsed time display with `Chronometer`.
- Status notification for each run.
- Out of scope: work that continues after the screen or the process ends. See [demo_job_service_design.md](demo_job_service_design.md) and [demo_work_manager_design.md](demo_work_manager_design.md).

### 1.3 Learning Objectives
- Learn how to start, cancel, and shut down a `ScheduledExecutorService`.
- Pass results from a worker thread to the UI with `LiveData.postValue()`.
- Understand the limits of in-process scheduling compared with system schedulers.

### 1.4 References
- [ScheduledExecutorService Documentation](https://developer.android.com/reference/java/util/concurrent/ScheduledExecutorService)
- [Background Tasks Overview](https://developer.android.com/guide/background)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Select the interval (0-100 seconds) with a `SeekBar`. It is disabled while the task is running.
- **FR-02**: Start and stop the periodic task with one button.
- **FR-03**: Show a toast if the interval is zero when starting.
- **FR-04**: Show the running state and the elapsed time as `HH:MM:SS`.
- **FR-05**: Post a status notification each time the task runs, if the notification permission is granted.
- **FR-06**: Shut down the scheduler and close the screen from the exit menu.

### 2.2 Non-Functional Requirements
- **NFR-01**: The periodic task must run off the main thread.
- **NFR-02**: Reactive state management via `LiveData` and Data Binding.

### 2.3 Use Cases
- **UC-01**: Start / Stop Task (`SchedulerViewModel.toggleCounter()`)
- **UC-02**: Handle Task Run (`onControllerListener.TimeArrive()`)
- **UC-03**: Exit (`SchedulerViewModel.finishTask()`)

---

## 3. Design

### 3.1 Design Overview
The module follows MVVM without separate Domain and Data layers, and without Hilt:
- **View**: `DemoScheduleServiceAct` renders the state, runs the `Chronometer`, and posts the notification.
- **ViewModel**: `SchedulerViewModel` holds the state and creates the controller.
- **Controller**: `SchedulerController` owns the `ScheduledExecutorService` and reports through `onControllerListener`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoScheduleServiceAct"] --> VM["SchedulerViewModel"]
    VM --> Ctrl["SchedulerController"]
    Ctrl --> SES["ScheduledExecutorService"]
    SES --> Task["MyScheduleTask"]
    Task -->|onControllerListener| VM
    VM -->|LiveData| UI
    UI --> Noti["Status notification"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoScheduleServiceAct {
        -ActivityDemoScheduleServiceBinding mBinding
        -SchedulerViewModel mViewModel
        -handleRunningState(Boolean isRunning)
        -handleTaskArrive(Long millisecond)
        -hasNotificationPermission() boolean
    }
    class SchedulerViewModel {
        -SchedulerController mController
        -MutableLiveData mIsRunning
        -MutableLiveData mPeriodicTime
        -MutableLiveData mArriveTime
        -MutableLiveData mFinishEvent
        -MutableLiveData mToastEvent
        +setPeriodicTime(long time)
        +toggleCounter()
        +finishTask()
        #onCleared()
    }
    class SchedulerController {
        -ScheduledExecutorService mService
        -ScheduledFuture mFuture
        -onControllerListener mListener
        -long mStartTime
        +registerListener(onControllerListener listener)
        +startScheduledTask(long period)
        +stopScheduledTask()
        +finishScheduledTask()
    }
    class onControllerListener {
        <<interface>>
        +TimeArrive(long millisecond)
        +finishUI()
    }
    class MyScheduleTask {
        +run()
    }

    DemoScheduleServiceAct --> SchedulerViewModel : observes
    SchedulerViewModel --> SchedulerController : controls
    SchedulerViewModel --> onControllerListener : implements anonymously
    SchedulerController --> MyScheduleTask : schedules
    MyScheduleTask --> onControllerListener : notifies
```

### 3.4 Interaction Design
1. **Set Interval**: The `SeekBar` updates `mPeriodicTime`.
2. **Start**: `toggleCounter()` starts the schedule. The first run happens after one full interval.
3. **Run**: `MyScheduleTask` runs on the worker thread and reports the time since start. The ViewModel posts it to `mArriveTime`.
4. **Notify**: `DemoScheduleServiceAct` checks the permission and posts a status notification.
5. **Stop**: `toggleCounter()` cancels the schedule and stops the `Chronometer`.
6. **Exit**: `finishTask()` shuts down the scheduler, and `mFinishEvent` closes the screen.

### 3.5 State Design

| State | Status text | `SeekBar` | Button |
| :--- | :--- | :--- | :--- |
| Waiting (`mIsRunning` is false) | `label_waiting` | Enabled | Start |
| Running (`mIsRunning` is true) | `label_running` | Disabled | Stop |

### 3.6 Data Design
- The interval and state are kept in memory by `SchedulerViewModel`. Nothing is persisted.

---

## 4. Implementation

### 4.1 Key Components
- **`SchedulerController`**: Starts, cancels, and shuts down the schedule on a single worker thread.
- **`SchedulerViewModel`**: Checks the interval and exposes state and events as `LiveData`.
- **`DemoScheduleServiceAct`**: Hosts Data Binding, the `Chronometer`, and the notification.

### 4.2 APIs Used
- `java.util.concurrent.ScheduledExecutorService` and `ScheduledFuture`
- `android.widget.Chronometer` and `android.widget.SeekBar`
- `Utils.makeStatusNotification()` for the notification

### 4.3 Permissions & Configuration
- `android.permission.POST_NOTIFICATIONS` (API 33+), requested by `MainActivity`. This screen only checks it.

### 4.4 Lifecycle Management
- The schedule survives configuration changes in the ViewModel.
- `onCleared()` cancels the schedule. Only the exit menu also shuts down the `ScheduledExecutorService`.

### 4.5 Error Handling
- Starting with a zero interval shows a toast.
- If the scheduler does not end within 5 seconds, it is forced to stop.
- Without the notification permission, the run is only logged.

---

## 5. Verification

### 5.1 Test Scenarios
- Set an interval, start the task, and wait for two runs.
- Start with a zero interval.
- Stop the task, and exit from the menu.
- The module has no automated tests yet.

### 5.2 Expected Results
- A notification appears after each interval, and the elapsed time advances.
- A zero interval shows a toast and does not start the task.
- After stopping, no more notifications appear.

### 5.3 Known Limitations
- While the screen is in the background, notifications are not posted. Only the latest run is reported when the screen returns.
- The schedule ends with the screen or the process.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Executors Guide](https://developer.android.com/develop/background-work/background-tasks/asynchronous/java-threads)
