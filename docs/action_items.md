# Action Items

Code issues found while aligning the design documents with the code. They were found by reading the code and are not reproduced on a device unless noted.

| ID | Module | Priority | Issue | Suggested Fix | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| ACT-001 | DEMO-SYS-002 Alarm | Low | Error messages and the notification text are hard-coded (`IN-01`). | Move them to `strings.xml` in both languages. | Open |
| ACT-002 | DEMO-SYS-002 Alarm | Low | `mErrorMessage` is plain `LiveData`, so the toast can show again after a configuration change (`CQ-13`). | Use `SingleLiveEvent`. | Open |
| ACT-003 | DEMO-SYS-003 System Monitor | Medium | Polling continues while the screen is in the background (`NFR-01`). | Poll only while the `LiveData` is active. | Open |
| ACT-004 | DEMO-SYS-003 System Monitor | Medium | When the screen is closed and reopened quickly, the late `onCleared()` of the old ViewModel can stop polling for the new one. | Same fix as ACT-003. | Open |
| ACT-005 | DEMO-SYS-003 System Monitor | Low | The memory card shows available RAM while the storage card shows used space, without labels. | Show used RAM, or label the values. | Open |
| ACT-006 | DEMO-SYS-004 Service | High | Leaving the screen while bound never unbinds. `ServiceHelper` stays marked as bound, so reopening the screen unbinds with a new `Activity`, which is likely to crash with `Service not registered`. | Unbind in `onDestroy()`, or bind with the application context. | Open |
| ACT-007 | DEMO-SYS-004 Service | High | `registerReceiver()` with flags needs API 26, but `minSdk` is 24, so the screen is likely to crash on API 24-25. | Use `ContextCompat.registerReceiver()`, as in the Alarm demo. | Open |
| ACT-008 | DEMO-SYS-004 Service | Medium | `LocalService`, `RemoteService`, and the log receiver are exported, so other apps can start the services or fake log entries. | Set them to not exported. | Open |
| ACT-009 | DEMO-SYS-004 Service | Medium | `ServiceHelper` keeps remote mode after the screen closes, but a new ViewModel shows local mode. | Initialize `mRemoteMode` from `ServiceHelper`. | Open |
| ACT-010 | DEMO-SYS-001 HandlerThread | High | `HandlerThreadRepositoryImpl` is a singleton that reuses one `MyHandlerThread`. After the screen closes and quits the thread, reopening it calls `start()` on a finished thread, which throws `IllegalThreadStateException`. | Create a new `MyHandlerThread` in `start()`. | Open |
| ACT-011 | DEMO-SYS-001 HandlerThread | Low | Toast messages are hard-coded (`IN-01`) and use plain `LiveData`, so they can show again after a configuration change (`CQ-13`). | Use `strings.xml` and `SingleLiveEvent`. | Open |
| ACT-012 | DEMO-SYS-001 HandlerThread | Low | If the task is started before the looper is ready, it is marked active but never runs. | Create the `Handler` from `getLooper()`, which waits for the looper. | Open |
| ACT-013 | DEMO-SYS-005 Job Service | High | The user-initiated job, which is the default, never calls `setNotification()`. API 34+ requires it soon after `onStartJob()`, or the system can report an ANR. | Call `setNotification()` in `onStartJob()` for user-initiated jobs. | Open |
| ACT-014 | DEMO-SYS-005 Job Service | Medium | `onStopJob()` calls `getStopReason()`, which needs API 31, but `minSdk` is 24. Stopping a running job can crash on older versions. | Check the API level first. | Open |
| ACT-015 | DEMO-SYS-005 Job Service | Low | Running and success status texts are hard-coded (`IN-01`), `ACTION_UPDATE` is unused (`CQ-06`), and the screen text says user-initiated jobs need API 35+ instead of 34+. | Use `strings.xml`, remove the constant, and correct the text. | Open |
| ACT-016 | DEMO-SYS-006 Notification | Medium | If the notification permission is denied, posting does nothing and the user gets no feedback (API 33+). | Check the permission before posting, and show a message or request it. | Open |
| ACT-017 | DEMO-SYS-006 Notification | Medium | `NOTIFICATION_ID` is `1`, the same as the foreground notification of `SecurService` and the second notification from `Utils.makeStatusNotification()`, which the Alarm demo uses. They can replace each other. | Use a unique ID, defined in `DemoAppConstants`. | Open |
| ACT-018 | DEMO-SYS-006 Notification | Low | The time is set once when the screen opens, so later posts show an old time. | Set the time in `onNotification()`. | Open |
| ACT-019 | DEMO-SYS-006 Notification | Low | The screen uses `findViewById` (`CQ-02`), has no Data Binding or MVVM (`CQ-12`, `AS-01`), and contains commented-out code (`CQ-06`). | Refactor to MVVM with Data Binding, or document it as an intentional exception for a simple demo. | Open |
