| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-HW-002 |
| **Title** | BLE Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# BLE Demo Design Document

This document outlines the architecture, design, and implementation details for the **BLE Demo** module (`com.adam.app.demoset.bluetooth`) in DemoApp. It shares the Repository, ViewModel, list adapter, and layout with the classic Bluetooth demo, described in [demo_bluetooth_design.md](demo_bluetooth_design.md). This document covers only the BLE screen.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to scan for Bluetooth Low Energy (BLE) devices for a limited time.

### 1.2 Scope
- Scan for BLE devices for 5 seconds, and list the devices that have a name.
- Show the details of a found device.
- Pair, unpair, and connect to a paired device with a classic RFCOMM socket.
- Out of scope: GATT connections, services and characteristics, and BLE advertising.

### 1.3 Learning Objectives
- Scan with `BluetoothLeScanner` and `ScanCallback`.
- Stop a scan after a fixed time to save battery.
- Compare a BLE scan with the classic discovery.

### 1.4 References
- [Find BLE Devices](https://developer.android.com/develop/connectivity/bluetooth/ble/find-ble-devices)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Start a scan when the Bluetooth switch turns on, and stop it after 5 seconds.
- **FR-02**: List each found device once, if it has a name.
- **FR-03**: Show the name, address, and pairing state when the user taps a found device.
- **FR-04**: List the paired devices, and update them when the pairing state changes.
- **FR-05**: Connect to a paired device when the user taps its name.
- **FR-06**: Turn Bluetooth on or off with a switch.

### 2.2 Non-Functional Requirements
- **NFR-01**: Limit the scan time to save battery.
- **NFR-02**: Connect outside the main thread.
- **NFR-03**: Stop the scan when the screen is destroyed.

### 2.3 Use Cases
- **UC-01**: Scan BLE Devices (`BluetoothRepository`)
- **UC-02**: Show Device Details (`DemoBLEActivity`)
- **UC-03**: Connect to Paired Device (`DemoBLEActivity`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoBLEActivity` with the shared `BluetoothViewModel` and `BTDeviceListAdapter`.
- **Data**: The shared `BluetoothRepository` starts the scan and collects the results in its `ScanCallback`.
- The Activity opens the socket itself, and does not use `ConnectTask`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoBLEActivity"] --> VM["BluetoothViewModel"]
    VM --> Repo["BluetoothRepository"]
    Repo -->|startScan, stopScan| Scanner["BluetoothLeScanner"]
    Scanner -->|ScanCallback| Repo
    Repo -->|device list| UI
    UI -->|new thread| Socket["BluetoothSocket (RFCOMM)"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoBLEActivity {
        -long SCAN_PERIOD$
        -UUID SPP_UUID$
        ~BTReceiver mBTReceiver
        -BluetoothSocket mSocket
        -BluetoothViewModel mViewModel
        -BTDeviceListAdapter mScanAdapter
        -BTDeviceListAdapter mPairedAdapter
        -startBLEScan()
        -stopBLEScan()
        -showDeviceInfo(BtDeviceItem item)
        -connectDevice(BluetoothDevice device, int position)
        -updateBTStateUI()
    }
    class BluetoothViewModel {
        +startBleScan()
        +stopBleScan()
        +getScanDevices() LiveData
        +getPairedDevices() LiveData
        +refreshPairedDevices()
    }
    class BluetoothRepository {
        -ScanCallback mBleScanCallback
        +startBleScan()
        +stopBleScan()
        +addDiscoveredDevice(BluetoothDevice device)
        +clearDiscoveredDevices()
    }
    class BTDeviceListAdapter {
        +setData(List~BluetoothDevice~ devices)
    }

    DemoBLEActivity --> BluetoothViewModel : observes
    DemoBLEActivity --> BTDeviceListAdapter : shows lists
    BluetoothViewModel --> BluetoothRepository : uses
```

### 3.4 Interaction Design
1. **Open**: The Activity asks for the permissions if needed. If Bluetooth is on, the switch turns on and starts a scan.
2. **Scan**: The Repository clears the list, starts the scan, and adds each new device with a name.
3. **Stop**: After 5 seconds, a delayed task stops the scan.
4. **Details**: Tapping a found device opens a dialog with its details.
5. **Connect**: Tapping a paired device opens an RFCOMM socket with the Serial Port Profile (SPP) UUID, and shows the result in a toast.

### 3.5 State Design
- The Repository state is `SCANNING` during a scan and `IDLE` afterwards. This screen does not show it, and uses toasts for start and stop.
- The switch follows the Bluetooth state of the device.

### 3.6 Data Design
- The found devices are kept in memory in the shared Repository. A new scan clears them.

---

## 4. Implementation

### 4.1 Key Components
- **`DemoBLEActivity`**: Handles the switch, the scan time, the device details, and the connection.
- **`BluetoothRepository`**: Runs the BLE scan and collects the devices.

### 4.2 Android APIs Used
- `android.bluetooth.le.BluetoothLeScanner`, `ScanCallback`, and `ScanResult`
- `BluetoothDevice.createRfcommSocketToServiceRecord()`

### 4.3 Permissions & Configuration
- The same permissions as the classic Bluetooth demo.
- `BLUETOOTH_SCAN` is declared with `neverForLocation`.

### 4.4 Lifecycle Management
- The receivers are registered in `onCreate()` and unregistered in `onDestroy()`.
- `onDestroy()` stops the scan.

### 4.5 Error Handling
- Without Bluetooth, the status shows "not supported" and the switch is disabled.
- A failed scan is written to Logcat, and the state returns to `IDLE`.
- A failed connection shows a toast and closes the socket.

---

## 5. Verification

### 5.1 Test Scenarios
- Open the screen near a BLE device that sends its name.
- Tap a found device.
- Turn Bluetooth off and on with the switch.
- Leave the screen during a scan.
- The module has no automated tests yet.

### 5.2 Expected Results
- Named devices appear within 5 seconds, each only once.
- The dialog shows the name, address, and pairing state.
- Turning Bluetooth on starts a new scan.

### 5.3 Known Limitations
- Devices without a name are not listed.
- The connection uses classic Bluetooth, so it does not work with devices that support only BLE.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [BLE Overview](https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview)
- [BluetoothLeScanner Reference](https://developer.android.com/reference/android/bluetooth/le/BluetoothLeScanner)
