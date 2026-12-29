| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-001 |
| **Title** | Bluetooth Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Bluetooth Demo Design Document

This document outlines the architecture, design, and implementation details for the **Bluetooth Demo** module (`com.adam.app.demoset.bluetooth`) in DemoApp. The package also holds the BLE demo, which shares the Repository, ViewModel, and layout and is described in [demo_ble_design.md](demo_ble_design.md).

---

## 1. Overview

### 1.1 Purpose
Demonstrates classic Bluetooth: finding nearby devices, pairing, and connecting with an RFCOMM socket.

### 1.2 Scope
- Turn Bluetooth on and off through the system dialogs.
- Find nearby devices, and list them together with the paired devices.
- Pair and unpair a device.
- Connect to a paired device and disconnect again.
- Out of scope: sending or receiving data, and accepting connections as a server.

### 1.3 Learning Objectives
- Request the Bluetooth permissions, which differ before and after API 31.
- Receive discovery and pairing broadcasts, and handle each action with an enum constant.
- Open an RFCOMM socket on a background thread.
- Share one Repository between two screens with Hilt.

### 1.4 References
- [Bluetooth Overview](https://developer.android.com/develop/connectivity/bluetooth)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Ask for the Bluetooth permissions when the screen opens.
- **FR-02**: Start a discovery when Bluetooth is on, and again whenever it is turned on.
- **FR-03**: Show a dialog while the discovery is running.
- **FR-04**: List the found devices and the paired devices.
- **FR-05**: Pair or unpair a device with its button.
- **FR-06**: Connect to a paired device by tapping its name, and disconnect by tapping again.
- **FR-07**: Turn Bluetooth on or off with a switch.

### 2.2 Non-Functional Requirements
- **NFR-01**: Connect outside the main thread.
- **NFR-02**: Cancel the discovery before connecting, and when the screen is stopped.
- **NFR-03**: Update only the changed list items.

### 2.3 Use Cases
- **UC-01**: Discover Devices (`BluetoothRepository`)
- **UC-02**: Pair or Unpair Device (`DemoBTAct`)
- **UC-03**: Connect to Device (`ConnectTask`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoBTAct`, `BluetoothViewModel`, and `BTDeviceListAdapter`.
- **Data**: `BluetoothRepository` (singleton) holds the found devices and the Bluetooth state. `BTReceiver` writes the system broadcasts into it.
- The Activity handles pairing, the enable and disable dialogs, and `ConnectTask`.
- Hilt provides the Repository and the receiver. There is no Domain layer.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoBTAct"] --> VM["BluetoothViewModel"]
    VM --> Repo["BluetoothRepository"]
    Repo --> Adapter["BluetoothAdapter"]
    System["Bluetooth broadcasts"] --> Rec["BTReceiver"]
    Rec -->|state, found devices| Repo
    Rec -->|app broadcast| UI
    UI -->|new thread| Task["ConnectTask"]
    Task --> Socket["BluetoothSocket"]
    Task -->|app broadcast: result| UI
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoBTAct {
        ~BTReceiver mBTReceiver
        -BluetoothViewModel mViewModel
        -BTDeviceListAdapter mScanAdapter
        -BTDeviceListAdapter mPairedAdapter
        -initializeBluetoothWithPermissions()
        -autoDiscoveryIfBTOn()
        -pairDevice(BluetoothDevice device)
        -unpairDevice(BluetoothDevice device)
    }
    class BluetoothViewModel {
        -BluetoothRepository mRepository
        -MutableLiveData mPairedDevices
        -MutableLiveData mConnectedPosition
        -MutableLiveData mIsConnected
        +getScanDevices() LiveData
        +getPairedDevices() LiveData
        +getBtState() LiveData
        +refreshPairedDevices()
        +updateConnectionState(int position, boolean isConnected)
        +startDiscovery()
        +cancelDiscovery()
    }
    class BluetoothRepository {
        -BluetoothAdapter mBTAdapter
        -MutableLiveData mDiscoveredDevices
        -MutableLiveData mBtState
        +startDiscovery()
        +cancelDiscovery()
        +addDiscoveredDevice(BluetoothDevice device)
        +clearDiscoveredDevices()
        +getPairedDevices() List
        +isBluetoothEnabled() boolean
    }
    class BtState {
        <<enumeration>>
        OFF
        ON
        SCANNING
        IDLE
        CONNECTING
        CONNECTED
        DISCONNECTED
        ERROR
    }
    class BTReceiver {
        -BluetoothRepository mRepository
        +onReceive(Context context, Intent intent)
    }
    class BTAction {
        <<enumeration>>
        STATE_CHANGED
        DISCOVERY_STARTED
        DISCOVERY_FINISHED
        FOUND
        BOND_STATE_CHANGED
        +by(String key)$ BTAction
        +process(Context context, Intent intent, BluetoothRepository repository)*
    }
    class ConnectTask {
        -BluetoothSocket mSocket
        +run()
        +cancel()
        -sendConnectInfo(boolean isConnected)
    }
    class BTDeviceListAdapter {
        +setData(List~BluetoothDevice~ devices)
        +clearItems()
        +updateConnectionState(int position, boolean isConnected)
    }
    class BtDeviceItem {
        -BluetoothDevice mDevice
        -boolean mIsConnected
    }

    DemoBTAct --> BluetoothViewModel : observes
    DemoBTAct --> BTReceiver : registers
    DemoBTAct --> ConnectTask : starts and cancels
    DemoBTAct --> BTDeviceListAdapter : shows lists
    BTDeviceListAdapter --> BtDeviceItem : displays
    BluetoothViewModel --> BluetoothRepository : uses
    BluetoothRepository --> BtState : reports
    BTReceiver --> BTAction : selects
    BTAction --> BluetoothRepository : updates
```

### 3.4 Interaction Design
1. **Open**: The Activity registers both receivers and asks for the permissions. If Bluetooth is on, it loads the paired devices and starts a discovery.
2. **Discover**: The system reports each device to `BTReceiver`, which adds it to the Repository. The scanning dialog closes when the discovery ends.
3. **Pair**: The Activity calls `createBond()` or removes the bond. The bond broadcast refreshes the paired list.
4. **Connect**: `ConnectTask` tries each service UUID of the device until one connects, and sends the result as a broadcast.
5. **Disconnect**: The next tap on a paired device closes the socket.

### 3.5 State Design

| State | Set when |
| :--- | :--- |
| `ON`, `OFF` | The Bluetooth state changes |
| `SCANNING` | A discovery or BLE scan starts |
| `IDLE` | A discovery or scan ends |

- The other constants of `BtState` are not used. The connection state is kept in the ViewModel.

### 3.6 Data Design
- The found devices are kept in memory in the singleton Repository, so both Bluetooth screens share them.
- The system stores the paired devices.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoBTAct`**: Shows the lists, and handles permissions, pairing, and connecting.
- **`BluetoothRepository`**: Starts and stops the discovery, and holds the results.
- **`BTReceiver`**: Handles the system broadcasts, with one `BTAction` constant for each action.
- **`ConnectTask`**: Opens the RFCOMM socket.
- **`BTDeviceListAdapter`**: Shows found or paired devices.

### 4.2 Android APIs Used
- `android.bluetooth.BluetoothAdapter`, `BluetoothDevice`, and `BluetoothSocket`
- `BluetoothDevice.removeBond()` and the action `REQUEST_DISABLE` (both hidden APIs)
- `android.content.BroadcastReceiver`

### 4.3 Permissions & Configuration
- API 31+: `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, and `BLUETOOTH_ADVERTISE`
- `ACCESS_COARSE_LOCATION` and `ACCESS_FINE_LOCATION`
- Before API 31: `BLUETOOTH` and `BLUETOOTH_ADMIN`, granted at installation
- The manifest requires the features `android.hardware.bluetooth` and `android.hardware.bluetooth_le`.

### 4.4 Lifecycle Management
- The receivers are registered in `onCreate()` and unregistered in `onDestroy()`.
- `onStop()` cancels the discovery.

### 4.5 Error Handling
- Without Bluetooth, a toast is shown and the screen closes.
- Denied permissions show a toast on API 31+, or a dialog that closes the screen on older versions.
- A failed connection reports "not connected".

---

## 5. Verification

### 5.1 Test Scenarios
- Open the screen with Bluetooth on and off.
- Pair and unpair a nearby device.
- Connect to a paired device, and disconnect.
- Deny the permissions.
- The module has no automated tests yet. Emulators have limited Bluetooth support, so use real devices.

### 5.2 Expected Results
- Nearby devices appear in the list, and the scanning dialog closes at the end.
- A newly paired device appears in the paired list, and its button there is unpair.
- A connected device shows the connected text.

### 5.3 Known Limitations
- The screen has no button to search again. Turn Bluetooth off and on, or open the screen again.
- Unpairing and turning Bluetooth off use hidden APIs, which may not work on every device.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Connect Bluetooth Devices](https://developer.android.com/develop/connectivity/bluetooth/connect-bluetooth-devices)
- [Bluetooth Permissions](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions)
