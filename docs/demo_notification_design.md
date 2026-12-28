| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-006 |
| **Title** | Notification Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# Notification Demo Design Document

This document outlines the architecture, design, and implementation details for the **Notification Demo** module (`com.adam.app.demoset.notification`) in DemoApp. It posts, updates, and cancels one notification, and opens a result screen when the user taps it.

---

## 1. Overview

### 1.1 Purpose
Demonstrates the core notification flow on Android: creating a channel, posting a notification, changing it, removing it, and opening a screen from it.

### 1.2 Scope
- Notification channel with custom light and vibration, and no sound.
- Standard notification with a large icon.
- Update of an active notification to `BigPictureStyle`.
- Cancellation of an active notification.
- Tap navigation with `PendingIntent` and `TaskStackBuilder`.
- Out of scope: action buttons, inline reply, and custom layouts.

### 1.3 Learning Objectives
- Learn how to create a `NotificationChannel` on API 26+.
- Replace a notification by posting again with the same ID.
- Build a back stack for a screen opened from a notification.

### 1.4 References
- [Notifications Overview](https://developer.android.com/develop/ui/views/notifications)
- [Start an Activity from a Notification](https://developer.android.com/develop/ui/views/notifications/navigation)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Create the notification channel when the screen opens (API 26+).
- **FR-02**: Post a standard notification.
- **FR-03**: Update the active notification to show a big picture and new text.
- **FR-04**: Cancel the active notification.
- **FR-05**: Show a toast if there is no active notification to update or cancel.
- **FR-06**: Open the result screen and remove the notification when the user taps it.

### 2.2 Non-Functional Requirements
- **NFR-01**: Use an immutable `PendingIntent`.
- **NFR-02**: Define all user-facing text in `strings.xml`.

### 2.3 Use Cases
- **UC-01**: Post Notification (`onNotification()`)
- **UC-02**: Update Notification (`updateNotify()`)
- **UC-03**: Cancel Notification (`cancelNotify()`)
- **UC-04**: Open Result (`NotifyResultAct`)

---

## 3. Design

### 3.1 Design Overview
The module has two activities and no ViewModel, UseCase, or repository. `DemoNotificationAct` calls `NotificationManager` directly, and the layout calls its methods through `android:onClick`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoNotificationAct"] -->|build| Builder["NotificationCompat.Builder"]
    UI -->|channel, notify, cancel| NM["NotificationManager"]
    NM --> Noti["Notification"]
    Noti -->|tap, PendingIntent| Result["NotifyResultAct"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoNotificationAct {
        +NOTIFICATION_ID$ int
        -NOTY_CHANNEL_ID$ String
        -NotificationManager mManager
        -NotificationCompat.Builder mBuilder
        +onNotification(View v)
        +updateNotify(View view)
        +cancelNotify(View view)
        -notificationBuilder() NotificationCompat.Builder
        -getPendingIntent() PendingIntent
        -hasNotification() boolean
    }
    class NotifyResultAct {
        #onCreate(Bundle savedInstanceState)
    }
    class NotificationManager
    DemoNotificationAct --> NotificationManager : posts and cancels
    DemoNotificationAct --> NotifyResultAct : opens with PendingIntent
```

### 3.4 Interaction Design
1. **Open Screen**: `onCreate()` calls `notificationBuilder()`, which creates the channel and prepares the standard notification.
2. **Post**: `onNotification()` posts it with `NOTIFICATION_ID`.
3. **Update**: `updateNotify()` checks for an active notification, builds a new one with `BigPictureStyle`, and posts it with the same ID.
4. **Cancel**: `cancelNotify()` checks for an active notification and cancels it.
5. **Tap**: The system opens `NotifyResultAct` and removes the notification, because auto cancel is enabled.

### 3.5 State Design

| State | Post | Update | Cancel |
| :--- | :--- | :--- | :--- |
| No active notification | Shows the standard notification | Toast | Toast |
| Active notification | Replaces it with the standard notification | Shows the big picture | Removes it |

The state is read from `NotificationManager.getActiveNotifications()`.

### 3.6 Data Design
- No data is stored.
- The channel ID is `DemoAppConstants.NOTIFY_CHANNEL_ID_TEST`, and the notification ID is always `1`.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoNotificationAct`**: Creates the channel, and posts, updates, and cancels the notification.
- **`NotifyResultAct`**: Static screen that confirms the navigation from the notification.

### 4.2 Android APIs Used
- `android.app.NotificationManager` and `android.app.NotificationChannel`
- `androidx.core.app.NotificationCompat.Builder` and `BigPictureStyle`
- `android.app.PendingIntent`
- `TaskStackBuilder`

### 4.3 Permissions & Configuration
- `android.permission.POST_NOTIFICATIONS` (API 33+), requested by `MainActivity` and not by this screen.
- `NotifyResultAct` declares no parent activity in the manifest, so Back leaves the app instead of returning to the demo.

### 4.4 Lifecycle Management
- The notification stays after the screen is closed.
- The channel stays until the app is uninstalled. Creating it again has no effect on the settings chosen by the user.

### 4.5 Error Handling
- Update and cancel show a toast if there is no active notification.

---

## 5. Verification

### 5.1 Test Scenarios
- Post, update, and then cancel the notification.
- Update or cancel without an active notification.
- Tap the notification, and then press Back.
- The module has no automated tests yet.

### 5.2 Expected Results
- The notification appears, changes to a big picture, and disappears.
- A toast is shown if there is no active notification.
- The tap opens the result screen, and Back leads to the home screen.

### 5.3 Known Limitations
- Without the notification permission, nothing is shown after posting.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Create and Manage Notification Channels](https://developer.android.com/develop/ui/views/notifications/channels)
