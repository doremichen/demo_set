| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-HW-002 |
| **Title** | BLE Demo Design Document |
| **Category** | Hardware |
| **Status** | Approved |

# BLE Demo Design Document

This document outlines the architecture, design, and implementation details for the **BLE Demo** module (`com.adam.app.demoset.bluetooth`) in DemoApp.

---

## 1. Overview
Demonstrates Bluetooth Low Energy (BLE) scanning, advertising, and GATT connection.

---

## 2. Requirements
- **FR-01**: Scan for BLE devices, connect to GATT server, discover services, and read characteristics.

---

## 3. Design
```mermaid
graph TD
    UI["DemoBLEActivity"] --> VM["BluetoothViewModel"]
    VM --> Repo["BluetoothRepository"]
    Repo --> Gatt["BluetoothGatt"]
```

```mermaid
classDiagram
    class DemoBLEActivity
    class BluetoothViewModel
    class BluetoothRepository
    DemoBLEActivity --> BluetoothViewModel
    BluetoothViewModel --> BluetoothRepository
```

---

## 4. Implementation
- Uses `BluetoothLeScanner`, `BluetoothGattCallback`.

---

## 5. Verification
- Verify BLE scanning and GATT attribute read/write.

---

## 6. References
- [BLE Guide](https://developer.android.com/guide/topics/connectivity/bluetooth/ble-overview)
