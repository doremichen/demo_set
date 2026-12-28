| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-001 |
| **Title** | Bluetooth Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# Bluetooth Demo Design Document

This document outlines the architecture, design, and implementation details for the **Bluetooth Demo** module (`com.adam.app.demoset.bluetooth`) in DemoApp.

---

## 1. Overview
Demonstrates classic Bluetooth device discovery, pairing, and socket connection.

---

## 2. Requirements
- **FR-01**: Scan for Bluetooth devices, pair, and connect via RFCOMM sockets.

---

## 3. Design
```mermaid
graph TD
    UI["DemoBTAct"] --> VM["BluetoothViewModel"]
    VM --> Repo["BluetoothRepository"]
    Repo --> Rec["BTReceiver"]
    Repo --> Task["ConnectTask"]
```

```mermaid
classDiagram
    class DemoBTAct
    class BluetoothViewModel
    class BluetoothRepository
    class BTReceiver
    class ConnectTask
    DemoBTAct --> BluetoothViewModel
    BluetoothViewModel --> BluetoothRepository
    BluetoothRepository --> BTReceiver
    BluetoothRepository --> ConnectTask
```

---

## 4. Implementation
- Uses `BluetoothAdapter`, `BluetoothDevice`, and `BluetoothSocket`.

---

## 5. Verification
- Verify device discovery and connection states.

---

## 6. References
- [Bluetooth Overview](https://developer.android.com/guide/topics/connectivity/bluetooth)
