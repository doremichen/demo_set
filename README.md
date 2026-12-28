# 📱 DemoSet – Android Architecture & System Lab

[![Version](https://img.shields.io/badge/Version-v1.0.0-blue.svg)](https://github.com/)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-brightgreen.svg)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35-green.svg)](https://developer.android.com)
[![Last Updated](https://img.shields.io/badge/Last%20Updated-2025--02--23-orange.svg)](https://github.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

DemoSet is a comprehensive Android laboratory project designed to demonstrate **modern Android development (MAD)**, **system-level APIs**, **cross-layer architecture design**, and **advanced engineering patterns**. It serves as both a collection of technical labs and an architectural reference for production-ready applications.

---

## 📑 Table of Contents
1. [Project Topology & Multi-Module Structure](#-1-project-topology--multi-module-structure)
2. [Core Architecture & Design Principles](#-2-core-architecture--design-principles)
3. [Feature Labs & Technical Demos Index](#-3-feature-labs--technical-demos-index)
4. [Developer Quick Start & Build Guide](#-4-developer-quick-start--build-guide)
5. [Future Roadmap](#-5-future-roadmap)
6. [Author & License](#-6-author--license)

---

## 🧩 1. Project Topology & Multi-Module Structure

DemoSet utilizes a structured multi-module architecture to decouple features and optimize compilation and deployment strategies.

```mermaid
graph TD
    App[":app (Main Application Shell)"] --> SysMonitor[":features:sysmonitor (Static Library)"]
    App --> PrivateSpace[":features:privatespace (Internal Library)"]
    Dynamic[":features:dynamic_feature (On-Demand AAB)"] --> App
```

### Module Breakdown
* **`:app` (Android Application)**: The core container hosting global navigation, dependency injection root (`DemoApplication`), binders, services, storage labs, and UI demos.
* **`:features:sysmonitor` (Android Library)**: A standalone static module demonstrating feature decoupling, Clean Architecture, and real-time system metrics monitoring (`BatteryManager`, `StatFs`).
* **`:features:privatespace` (Android Library)**: Android 15 sandbox awareness and private profile security enforcement module.
* **`:features:dynamic_feature` (Dynamic Feature Module)**: Demonstrates on-demand module delivery via Play Feature Delivery / Split Install.

---

## 🧠 2. Core Architecture & Design Principles

The project strictly adheres to **Clean Architecture + MVVM**, ensuring that dependencies flow inwards. Class designs and layer responsibilities are strictly governed by the following rules:

```
[ UI (Presentation) Layer ]
 ├── Views: Activities, Fragments, Composables ([RULE-ARCH-07])
 └── ViewModels: State management & bridging ([RULE-ARCH-08])
          │  (interacts only with UseCases / Repository Interfaces)
          ▼
[ Application Layer ]
 ├── UseCases: Atomic business process orchestration ([RULE-ARCH-03])
 └── Domain Services: Multi-entity business logic ([RULE-ARCH-04])
          │
          ▼
[ Domain Layer (Core Business Logic) ]
 ├── Entities: Pure data models (Zero Android dependencies) ([RULE-ARCH-01])
 └── Repository Interfaces: Data operation contracts ([RULE-ARCH-02])
          ▲
          │ (implemented by)
[ Infrastructure Layer ]
 ├── Repository Implementations: Room, Retrofit, SharedPreferences ([RULE-ARCH-05])
 └── External Framework Wrappers: Sensors, Bluetooth, System APIs ([RULE-ARCH-06])
```

### Architectural Compliance Rules
* **`[RULE-ARCH-01]` Entities**: Pure data models representing core business objects. Zero dependencies on Android frameworks.
* **`[RULE-ARCH-02]` Repository Interfaces**: Contracts for data operations isolating core logic from persistence.
* **`[RULE-ARCH-03]` UseCases**: Atomic business action orchestrators following standardized execution patterns.
* **`[RULE-ARCH-04]` Domain Services**: Complex multi-entity business logic.
* **`[RULE-ARCH-05]` Repository Implementations**: Concrete data persistence logic (Room, SQLCipher, SharedPreferences, Retrofit).
* **`[RULE-ARCH-06]` External Framework Wrappers**: Bridges to device-specific APIs (Sensors, Bluetooth, Camera, JNI).
* **`[RULE-ARCH-07]` Views**: Dumb UI components responsible for rendering and interaction.
* **`[RULE-ARCH-08]` ViewModels**: Maintain UI state and bridge the View with the Domain layer (interacts **only** with UseCases or Repository Interfaces).

### Google Hilt DI Strategy
* **Lifecycle Management**: `@HiltAndroidApp` in `DemoApplication.java`, `@AndroidEntryPoint` across activities/fragments, and `@HiltViewModel` for ViewModels.
* **`@Binds` vs `@Provides`**: Use `@Binds` in abstract modules for interface-to-implementation mapping (zero overhead); use `@Provides` for third-party or complex initializations (Retrofit, Room).

---

## 🔬 3. Feature Labs & Technical Demos Index

The following feature labs correspond directly to the application menu defined in [`item_data_res.xml`](file:///E:/AndroidStudioProjects/DemoApp/app/src/main/res/xml/item_data_res.xml):

### ⚙️ System (`@string/category_system`)
* **System Monitor (`SysMonitorActivity`)**: Standalone module (`:features:sysmonitor`) for real-time battery, storage, and memory tracking.
* **Services & Job Scheduling (`DemoServiceActivity`, `DemoJobSvrAct`, `DemoScheduleServiceAct`)**: Started/bound services, job service scheduling, and modern job constraints.
* **Alarms & Notifications (`DemoAlarmAct`, `DemoNotificationAct`)**: Alarm scheduling strategies and advanced notification channels.
* **System UI & Quick Settings (`DemoSysUIAct`, `QuickSettingActivity`)**: Immersive mode, window insets, and custom Quick Settings tiles.
* **WorkManager (`DemoExecuteTaskAct`, `DemoWorkMangerAct`, `DemoWorkManagerMainAct`)**: Deferred background execution and task chains.
* **Concurrency & Parsers (`DemoMyHandlerThreadAct`, `DemoSimpleCoroutineAct`, `DemoXmlParserAct`)**: HandlerThread implementation, Coroutines flows, and XML parsing.
* **System Control (`PermissionDemoActivity`, `DemoShutdownActivity`)**: Runtime permission workflows and programmatic shutdown.

### 🛡️ Security (`@string/category_security`)
* **Device Administration (`DemoDeviceAdminAct`)**: Device policy manager for screen locking and administrative privileges.
* **Database Encryption (`DemoEncryptionAct`)**: SQLCipher full-DB encryption and field-level AES-GCM Keystore protection.
* **Encrypted SharedPreferences (`DemoEncryptedSharedPrefsAct`)**: Hardware-backed secure key-value storage.
* **Biometric Authentication (`DemoBiometricAct`)**: BiometricPrompt integration with device credential fallback.
* **Privacy Capture (`PrivacyCaptureActivity`)**: Version-aware screen capture / recording detection (Android 14/15) with `FLAG_SECURE`.
* **Private Space (`PrivateSpaceActivity`)**: Sandbox awareness and private profile detection module (`:features:privatespace`).

### 🔌 Hardware (`@string/category_hardware`)
* **Bluetooth & BLE (`DemoBTAct`, `DemoBLEActivity`)**: Clean Architecture Bluetooth module with reactive `BtState` and scan callbacks.
* **Camera2 (`DemoCamera2Act2`)**: Advanced Camera2 API featuring an Enum UseCase bridge, dedicated state machine, and Visitor pattern.
* **CameraX (`CameraXActivity`)**: Lifecycle-aware camera integration for live preview and image analysis.
* **Video Recording & Flashlight (`DemoVideoRecordAct`, `FlashLightWelcomeAct`)**: Video capture management and hardware flashlight control.

### 📱 UI & Presentation (`@string/category_ui`)
* **Animations & Media (`DemoGifAct`)**: Custom GIF rendering and path animations.
* **Floating Windows & Dialogs (`DemoFloatingDialogAct`, `DemoFloatingWindowAct`)**: Overlay dialogs and floating window permissions.
* **Layouts & Material Widgets (`DemoTableAct`, `MaterialDemoAct`)**: Table layouts and Material 3 widget components.
* **DataBinding & Navigation (`DemoBindingAct`, `DemoNavigationAct`)**: Reactive UI binding and Jetpack Navigation.
* **Advanced Graphics (`DemoGraphicsAct`)**: 2D Canvas shaders and 3D OpenGL ES rendering engine.
* **Compose & Reactive Flows (`DemoComposeAct`, `FlowLabActivity`, `PagingLabActivity`)**: Jetpack Compose adaptive layouts, SharedFlow/StateFlow lab, and Paging 3.

### 💾 Storage (`@string/category_storage`)
* **File Explorer (`FileExploreAct`)**: Scoped storage file browsing and management.
* **SQLite & ContentProvider (`DemoDatabaseAct`)**: Legacy database content provider sharing.
* **Room Database (`DemoRoomAct`)**: Modern SQLite object mapping via Room.
* **USB OTG Storage (`DemoUsbActivity`)**: External USB mass storage file access using `libaums`.
* **DataStore (`DataStoreDemoAct`)**: Type-safe preferences storage (Java & Kotlin implementations).

### 📡 IPC (`@string/category_ipc`)
* **Share Action Provider (`DemoShareProvideAct`)**: UseCase-driven intent sharing and secure `FileProvider` URIs.
* **JNI & Native Code (`DemoJniAct`)**: Java ↔ C++ bridge (`demo-native.cpp`) for high-performance calculations and ABI checks.
* **Binder IPC (`DemoBinderAct`)**: Inter-process communication via AIDL (`IMyAidlInterface`) and Messenger services.

### 🌐 Network (`@string/category_network`)
* **Wi-Fi Management (`DemoWifiAct2`)**: Wi-Fi state monitoring and configuration.
* **Retrofit + Coroutine (`DemoRetrofitCoroutineAct`)**: REST API integration using Retrofit and Kotlin Coroutines.

### 🤖 AI / Machine Learning (`@string/category_ai`)
* **TensorFlow Lite (`TFLiteActivity`)**: On-device image classification with MobileNet quantized models.
* **ML Kit (`MLKitActivity`)**: Barcode scanning, face tracking, and OCR text recognition.

### 📦 Dynamic Delivery (`@string/category_dynamic`)
* **Dynamic Feature Module (`DynamicDeliveryActivity`)**: On-demand feature module download and installation via Play Core / Split Install (`:features:dynamic_feature`).

### ⚡ Performance & Diagnostics (`@string/category_performance`)
* **LeakCanary (`LeakDemoActivity`)**: In-app memory leak detection and reporting.
* **App Startup (`StartupDemoActivity`)**: Synchronous vs asynchronous initialization benchmarks.
* **Benchmarking (`BenchmarkDemoActivity`)**: Micro-benchmarks and Macro-benchmark frame metrics.
  * **App Startup**: Synchronous vs asynchronous coroutine initialization.
  * **Benchmarking**: Micro-benchmarks (sorting algorithms) and Macro-benchmarks (Frame metrics / Jank detection).

---

## 🛠️ 4. Developer Quick Start & Build Guide

### Prerequisites
* **Android Studio**: Jellyfish / Koala or newer.
* **Android SDK**: Min API 24, Target/Compile API 35.
* **NDK**: Version 27+ (required for JNI C++ compilation via CMake).

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/DemoSet.git
   ```
2. Sync project with Gradle files in Android Studio.
3. Select the target device/emulator (API 24 to API 35+) and click **Run**.

### Signing & Release Configuration
* Pre-configured signing keystore is located under `SingApk/SignDemo.jks` for local release testing.
* System app platform signing keys (`platform.pk8`, `platform.x509.pem`) are included for privileged system-level testing if deployed onto custom ROM system images.

---

## 🚀 5. Future Roadmap
* **On-Device Generative AI**: Integrating Gemini Nano via Google AI Edge SDK.
* **Predictive Back Gestures**: System back navigation animations for Android 14+.
* **Health Connect API**: Centralized health and fitness tracking migration.
* **Automated Testing Suite**: Expanding Hilt-based unit tests, Compose UI tests, and Macrobenchmark automation.

---

## 👨‍author 6. Author & License
* **Author**: Adam Chen
* **License**: This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
