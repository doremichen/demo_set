| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-NET-001 |
| **Title** | WiFi Demo Design Document |
| **Category** | Network |
| **Status** | Approved |

# WiFi Demo Design Document

This document outlines the architecture, design, and implementation details for the **WiFi Demo** module (`com.adam.app.demoset.wifi2`) in DemoApp.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to scan for Wi-Fi networks, connect to one of them, and watch the Wi-Fi state. The way to connect differs before and after API 29.

### 1.2 Scope
- Request the location permission, which Wi-Fi scans need.
- Watch the Wi-Fi state, and send the user to the Wi-Fi settings if it is off.
- Scan and show the networks with their details.
- Connect to a network with a password, and disconnect.
- Out of scope: turning Wi-Fi on or off, saving networks, and enterprise networks.

### 1.3 Learning Objectives
- Start a scan and receive its result with a broadcast.
- Connect with `WifiNetworkSpecifier` on API 29+, and with `WifiConfiguration` on older versions.
- Know that a network from `WifiNetworkSpecifier` belongs only to this app and ends with the request.
- Use one base class for several dialogs.

### 1.4 References
- [Wi-Fi Scanning](https://developer.android.com/develop/connectivity/wifi/wifi-scan)
- [Wi-Fi Network Request API](https://developer.android.com/develop/connectivity/wifi/wifi-bootstrap)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Request `ACCESS_FINE_LOCATION` when the screen opens.
- **FR-02**: Show a dialog with a button for the Wi-Fi settings if Wi-Fi is off.
- **FR-03**: Start a scan automatically when Wi-Fi is on.
- **FR-04**: Show SSID, BSSID, security, frequency, and signal level of each network. Mark the connected network.
- **FR-05**: Long press a network to connect. The user enters a password first.
- **FR-06**: Long press the connected network to disconnect. The user confirms first.
- **FR-07**: Show the progress of the scan and the connection, and a toast with the result.

### 2.2 Non-Functional Requirements
- **NFR-01**: Start the scan outside the main thread.
- **NFR-02**: Hide the differences between Android versions from the Activity.
- **NFR-03**: Do not write the password to the log.

### 2.3 Use Cases
- **UC-01**: Check Permission and Wi-Fi State (`DemoWifiAct2`, `WifiViewModel`)
- **UC-02**: Scan Networks (`WifiViewModel`)
- **UC-03**: Connect (`WifiViewModel`)
- **UC-04**: Disconnect (`WifiViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation (MVVM)**: `DemoWifiAct2`, `WifiViewModel`, `ApListAdapter`, and three dialogs.
- **System access**: `WifiController` wraps `WifiManager`. The ViewModel uses `ConnectivityManager` directly.
- **Model**: `WifiConnectData` has the SSID, the password, and the security text.
- `BaseWifiDialog` is a template: it creates the dialog, and each subclass sets the content and the buttons.
- The demo has no domain layer, and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoWifiAct2"] --> VM["WifiViewModel"]
    UI --> Dialogs["BaseWifiDialog subclasses"]
    Dialogs -->|WifiConnectData| UI
    VM --> Ctl["WifiController"]
    Ctl --> WM["WifiManager"]
    VM -->|network request| CM["ConnectivityManager"]
    WM -->|broadcasts| UI
    VM -->|LiveData| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoWifiAct2 {
        -WifiViewModel mViewModel
        -ApListAdapter mAdapter
        -WifiBroadcastReceiver mWifiReceiv
        -checkPermissions()
        -registerWifiReceiver()
        -onWifiItemClicked(ScanResult result)
    }
    class WifiViewModel {
        -WifiController mWifiCtl
        -ConnectivityManager mConnectivityManager
        -NetworkCallback mConnectionCallback
        -HandlerThread mScanHandlerThread
        +startScan()
        +fetchScanResults()
        +refreshState()
        +checkWifiEnabled() boolean
        +onWifiStateChanged(int state)
        +connect(WifiConnectData data)
        +disconnect()
    }
    class WifiController {
        -WifiManager mWifiManager
        +getConnectedSsid() String
        +isWifiEnabled() boolean
        +triggerScan()
        +getScanResults() List
        +createNetworkRequest(String ssid, String password, String capabilities) NetworkRequest
        +connectWifiBeforeQ(String ssid, String password, String capabilities)
        +disconnectWifiBeforeQ()
    }
    class WifiConnectData {
        -String mSsid
        -String mPassword
        -String mCapabilities
    }
    class ApListAdapter {
        +updateList(List list)
        +updateConnectedSsid(String ssid)
    }
    class BaseWifiDialog {
        <<abstract>>
        +create() AlertDialog
        #setupContent()*
        #setupButtons(AlertDialog dialog)*
    }
    class WifiConnectDialog
    class WifiDisconnectDialog
    class WifiRequestSettingDialog
    DemoWifiAct2 --> WifiViewModel : observes
    DemoWifiAct2 --> ApListAdapter
    DemoWifiAct2 ..> BaseWifiDialog : shows
    WifiViewModel --> WifiController : uses
    WifiViewModel ..> WifiConnectData
    WifiConnectDialog --|> BaseWifiDialog
    WifiDisconnectDialog --|> BaseWifiDialog
    WifiRequestSettingDialog --|> BaseWifiDialog
```

### 3.4 Interaction Design

Scan:
```mermaid
sequenceDiagram
    participant UI as DemoWifiAct2
    participant VM as WifiViewModel
    participant Ctl as WifiController
    participant Sys as Android system
    UI->>VM: refreshState()
    VM->>VM: startScan(), show the progress
    VM->>Ctl: triggerScan() on the scan thread
    Ctl->>Sys: start the scan
    Sys-->>UI: SCAN_RESULTS_AVAILABLE_ACTION
    UI->>VM: fetchScanResults()
    VM->>Ctl: getScanResults()
    VM-->>UI: new list, hide the progress
```

Connect on API 29+:
```mermaid
sequenceDiagram
    actor User
    participant UI as DemoWifiAct2
    participant VM as WifiViewModel
    participant CM as ConnectivityManager
    User->>UI: long press a network, enter the password
    UI->>VM: connect(data)
    VM->>CM: requestNetwork(request, callback)
    CM-->>User: system dialog to confirm
    alt connected
        CM-->>VM: onAvailable(network)
        VM->>CM: bindProcessToNetwork(network)
        VM-->>UI: SSID and success toast
    else canceled or failed
        CM-->>VM: onUnavailable()
        VM-->>UI: error toast
    end
```

### 3.5 State Management
- `WifiViewModel` has `LiveData` for the list, the connected SSID, the Wi-Fi state, the scan state, the progress message, and the toast.
- A progress message of 0 closes the progress dialog.
- While `mIsScanning` is true, no second scan is started. Only a scan broadcast, or turning Wi-Fi off, sets it back to false.
- The toast is normal `LiveData`, so a recreated Activity shows the last toast again.

### 3.6 Data Design
- The list uses `ScanResult` of the system directly. Nothing is saved.
- `WifiConnectData` with a password means connect. Without a password (null) it means disconnect.

| Text in `capabilities` | Connection on API 29+ |
| :--- | :--- |
| contains `WPA3` | WPA3 password |
| contains `WPA2` or `WPA` | WPA2 password |
| anything else | open network, the password is ignored |

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoWifiAct2`**: Requests the permission, receives the broadcasts, and shows the dialogs.
- **`WifiViewModel`**: Controls the scan and the connection, and keeps the state.
- **`WifiController`**: Wraps `WifiManager`, and creates the network request.
- **`ApListAdapter`**: Shows the networks, and handles the long press.
- **`WifiConnectDialog`**, **`WifiDisconnectDialog`**, **`WifiRequestSettingDialog`**: Dialogs based on `BaseWifiDialog`.

### 4.2 Android APIs Used
- `WifiManager`: `startScan()`, `getScanResults()`, and `getConnectionInfo()`
- API 29+: `WifiNetworkSpecifier`, `NetworkRequest`, `requestNetwork()`, and `bindProcessToNetwork()`
- Before API 29: `WifiConfiguration`, `addNetwork()`, and `enableNetwork()`
- `HandlerThread`, `BroadcastReceiver`, and `RecyclerView`

### 4.3 Permissions & Configuration
- Runtime permission: `ACCESS_FINE_LOCATION`. The location setting of the device must also be on.
- Manifest: `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`, `ACCESS_NETWORK_STATE`, `CHANGE_NETWORK_STATE`, and `ACCESS_COARSE_LOCATION`.
- The receiver uses `RECEIVER_EXPORTED` on API 33+.
- Android limits the number of scans on API 28+ (four scans in two minutes for an app in the foreground).

### 4.4 Lifecycle Handling
- The receiver is registered with the application context in `onCreate()`, and removed in `onDestroy()`.
- `onCleared()` releases the network request and stops the scan thread. On API 29+, this also ends the connection.
- The list is not refreshed when the user returns to the screen, unless the Wi-Fi state changes.

### 4.5 Error Handling
- If the permission is denied, only a toast is shown.
- If the connection fails on API 29+, a toast is shown. Before API 29, the screen always reports success.
- If the network is lost, a toast is shown and the app uses the normal network again.
- The result of `startScan()` is ignored.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks on a real device with location turned on:
1. Open the screen for the first time and allow the location permission.
2. Turn Wi-Fi off, and on again.
3. Long press a WPA2 network and enter the correct password.
4. Repeat with a wrong password.
5. Long press the connected network and confirm.

### 5.2 Expected Results
1. The list of networks is shown. This check can fail now, see below.
2. The dialog for the settings appears, and closes when Wi-Fi is on. A new list is shown.
3. The network is marked as connected (on API 29+ after a system dialog).
4. On API 29+, an error toast is shown.
5. The mark is removed.

### 5.3 Known Limitations
- The first scan starts before the user has answered the permission request. This scan is refused, and no new scan starts after the permission is given. The progress dialog cannot be canceled, and stays open until the system sends a scan result for another reason. The same happens if the permission is denied or location is off.
- On API 29+, disconnect ends only a connection that this screen has made. The normal Wi-Fi connection of the phone stays active, although its mark is removed.
- On API 29+, all network traffic of the app uses the new network, which may have no internet access.
- There is no button to scan again.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [WifiNetworkSpecifier](https://developer.android.com/reference/android/net/wifi/WifiNetworkSpecifier)
- [Location Permissions](https://developer.android.com/develop/sensors-and-location/location/permissions)
