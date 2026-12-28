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
4. [Design ID Mapping](#-4-design-id-mapping)
5. [Developer Quick Start & Build Guide](#-5-developer-quick-start--build-guide)
6. [Future Roadmap](#-6-future-roadmap)
7. [Author & License](#-7-author--license)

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

### 🔥 Highlight: Modularization Strategy vs. Dynamic Feature
The project demonstrates two distinct modularization approaches to handle scale and delivery requirements:

| Feature | **System Monitor** (`:features:sysmonitor`) | **Dynamic Feature** (`:features:dynamic_feature`) |
| :--- | :--- | :--- |
| **Plugin Type** | `com.android.library` (Android Library) | `com.android.dynamic-feature` |
| **Delivery** | **Static Integration**: Compiled into the main APK/Bundle. Available immediately upon installation. | **On-Demand**: Downloaded from Play Store at runtime. Reduces initial APK size. |
| **Dependency** | `:app` depends on `:features:sysmonitor`. | `:features:dynamic_feature` depends on `:app` (Reverse). |
| **Primary Goal** | Compilation speed, code visibility, and architectural decoupling (Lego-brick approach). | Storage optimization and modular feature roll-out. |
| **Tech Stack** | Java, Hilt, Clean Architecture, UseCases. | Kotlin, Play Core SplitCompat, AAB. |

### 🛠️ Gradle Configuration Notes
To ensure proper integration of these modular strategies, specific Gradle configurations are required:

1. **Static Modularization (`:features:sysmonitor`)**:
   * **`app/build.gradle`**: Must explicitly declare dependency.
     ```gradle
     dependencies {
         implementation project(':features:sysmonitor')
     }
     ```
   * **`features:sysmonitor/build.gradle`**: Uses standard library plugin.
     ```gradle
     plugins {
         id 'com.android.library'
     }
     ```

2. **Dynamic Delivery (`:features:dynamic_feature`)**:
   * **`app/build.gradle`**: Must register using the `dynamicFeatures` property.
     ```gradle
     android {
         dynamicFeatures = [':features:dynamic_feature']
     }
     ```
   * **`features:dynamic_feature/build.gradle`**: Uses dynamic feature plugin and depends on app.
     ```gradle
     plugins {
         id 'com.android.dynamic-feature'
     }
     dependencies {
         implementation project(':app')
     }
     ```

### 🔥 Highlight: Private Space Architecture (Android 15) (`:features:privatespace`)
The `:features:privatespace` module demonstrates a high-maturity implementation of **Sandbox Awareness** and **Domain Logic Orchestration**:
* **Version-Aware Strategy Pattern**: Utilizes `IProfileDetectionStrategy` with concrete implementations (`Android15PrivateSpaceStrategy` for API 35+ profile APIs and `LegacyProfileStrategy` for older Android versions) to securely check profile states.
* **Enum-Integrated UseCase Set (`PrivateSpaceUseCaseSet`)**: A highly optimized Domain Layer where all business logic strategies are encapsulated within a single Enum Dispatcher, reducing class bloat and improving cohesion.
* **Late-Binding DI Bridge (`PrivateSpaceUseCaseHandler`)**: Acts as a bridge wiring Hilt-provided singleton dependencies into the static Enum set at runtime.
* **Profile State Monitoring (`ProfileStateReceiver`)**: Broadcast receiver tracking system profile locking/unlocking events to trigger secure in-memory data sanitization (auto-wiping sensitive cache/tokens on lock).
* **Clean Architecture + MVVM + DataBinding**: Fully decoupled UI communicating via `PrivateSpaceViewModel` and `PrivateSpaceActivity`.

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

### 💉 Dependency Injection with Hilt
This project utilizes **Google Hilt** for standardized dependency injection across all modules, ensuring modularity, testability, and lifecycle awareness.

#### 🏗️ Hilt Architecture & Workflow
1. **Application Entry Point**: Initialized with `@HiltAndroidApp` in `DemoApplication.java` (creates `SingletonComponent`).
2. **Entry Points**: Activities and Fragments use `@AndroidEntryPoint` for member injection.
3. **ViewModel Injection**: ViewModels use `@HiltViewModel` and `@Inject` constructors.
4. **Clean Flow**: UI → ViewModel → UseCases → Repository (Interface) ⇄ Repository (Implementation via Hilt Module).

#### 🧩 `@Binds` vs `@Provides`: Choosing the Right Tool
| Feature | **`@Binds`** | **`@Provides`** |
| :--- | :--- | :--- |
| **Logic** | **Zero Logic**: Simply maps an implementation to an interface. | **Complex Logic**: Can include initialization, conditional logic, or builders. |
| **Class Source** | **Internal**: Use for classes you wrote and can annotate with `@Inject`. | **External/Complex**: Necessary for 3rd-party libraries (Retrofit, Room). |
| **Performance** | **Higher**: Dagger generates less code (no factory class). | **Standard**: Dagger generates a factory class. |
| **Definition** | An `abstract` method in an `interface` or `abstract class`. | A concrete `static` (preferred) or instance method. |

#### 🛠️ Best Practices
* **Constructor Injection**: Always prefer `@Inject constructor(...)` over member injection.
* **Interface Binding**: Use `@Binds` in abstract modules to map Domain interfaces to Data implementations.
* **Single Source of Truth**: Use `@Singleton` for Repositories and Database instances.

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

---

## 📋 4. Design ID Mapping

Each demo has a design document with a unique Design ID (`DEMO-<CATEGORY>-<SEQ>`), as defined in [CLASS_DESIGN_RULES.md](CLASS_DESIGN_RULES.md). The ID in the header of the design document is the source of truth, so update this table when an ID is added or changed. Known code issues are tracked in [action_items.md](docs/action_items.md).

### System (`SYS`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-SYS-001 | HandlerThread | `DemoMyHandlerThreadAct` | [demo_hanlder_thread_design.md](docs/demo_hanlder_thread_design.md) |
| DEMO-SYS-002 | Alarm | `DemoAlarmAct` | [demo_alarm_design.md](docs/demo_alarm_design.md) |
| DEMO-SYS-003 | System Monitor | `SysMonitorActivity` | [demo_sys_monitor_design.md](docs/demo_sys_monitor_design.md) |
| DEMO-SYS-004 | Demo Service | `DemoServiceActivity` | [demo_service_design.md](docs/demo_service_design.md) |
| DEMO-SYS-005 | Job Service | `DemoJobSvrAct` | [demo_job_service_design.md](docs/demo_job_service_design.md) |
| DEMO-SYS-006 | Notification | `DemoNotificationAct` | [demo_notification_design.md](docs/demo_notification_design.md) |
| DEMO-SYS-007 | Scheduler Service | `DemoScheduleServiceAct` | [demo_scheduler_service_design.md](docs/demo_scheduler_service_design.md) |
| DEMO-SYS-008 | System UI | `DemoSysUIAct` | [demo_system_ui_design.md](docs/demo_system_ui_design.md) |
| DEMO-SYS-009 | Work Manager | `DemoExecuteTaskAct` | [demo_work_manager_design.md](docs/demo_work_manager_design.md) |
| DEMO-SYS-010 | Work Manager Legacy 1 | `DemoWorkMangerAct` | [demo_work_manager_legacy_1_design.md](docs/demo_work_manager_legacy_1_design.md) |
| DEMO-SYS-011 | Work Manager Legacy 2 | `DemoWorkManagerMainAct` | [demo_work_manager_legacy_2_design.md](docs/demo_work_manager_legacy_2_design.md) |
| DEMO-SYS-012 | Quick Setting | `QuickSettingActivity` | [demo_quick_setting_design.md](docs/demo_quick_setting_design.md) |
| DEMO-SYS-013 | XML Parser | `DemoXmlParserAct` | [demo_xml_parser_design.md](docs/demo_xml_parser_design.md) |
| DEMO-SYS-014 | Simple Coroutine | `DemoSimpleCoroutineAct` | [demo_simple_coroutine_design.md](docs/demo_simple_coroutine_design.md) |
| DEMO-SYS-015 | Permission Model | `PermissionDemoActivity` | [demo_permission_model_design.md](docs/demo_permission_model_design.md) |
| DEMO-SYS-016 | Shutdown | `DemoShutdownActivity` | [demo_shutdown_design.md](docs/demo_shutdown_design.md) |

### Security (`SEC`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-SEC-001 | Device Admin | `DemoDeviceAdminAct` | [demo_device_admin_design.md](docs/demo_device_admin_design.md) |
| DEMO-SEC-002 | Encryption Database | `DemoEncryptionAct` | [demo_encryption_database_design.md](docs/demo_encryption_database_design.md) |
| DEMO-SEC-003 | Encrypted Shared Prefs | `DemoEncryptedSharedPrefsAct` | [demo_encrypted_prefs_design.md](docs/demo_encrypted_prefs_design.md) |
| DEMO-SEC-004 | Biometric | `DemoBiometricAct` | [demo_biometric_design.md](docs/demo_biometric_design.md) |
| DEMO-SEC-005 | Privacy Capture | `PrivacyCaptureActivity` | [demo_privacy_capture_design.md](docs/demo_privacy_capture_design.md) |
| DEMO-SEC-006 | Private Space | `PrivateSpaceActivity` | [demo_private_space_design.md](docs/demo_private_space_design.md) |

### Hardware (`HW`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-HW-001 | Bluetooth | `DemoBTAct` | [demo_bluetooth_design.md](docs/demo_bluetooth_design.md) |
| DEMO-HW-002 | BLE | `DemoBLEActivity` | [demo_ble_design.md](docs/demo_ble_design.md) |
| DEMO-HW-003 | Flash Light | `FlashLightWelcomeAct` | [demo_flash_light_design.md](docs/demo_flash_light_design.md) |
| DEMO-HW-004 | Camera 2 | `DemoCamera2Act2` | [demo_camera_design.md](docs/demo_camera_design.md) |
| DEMO-HW-005 | CameraX | `CameraXActivity` | [demo_camerax_design.md](docs/demo_camerax_design.md) |
| DEMO-HW-006 | Video Record | `DemoVideoRecordAct` | [demo_video_record_design.md](docs/demo_video_record_design.md) |

### UI & Presentation (`UI`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-UI-001 | Animation | `DemoGifAct` | [demo_animation_design.md](docs/demo_animation_design.md) |
| DEMO-UI-002 | Floating Alert Dialog | `DemoFloatingDialogAct` | [demo_floating_alert_dialog_design.md](docs/demo_floating_alert_dialog_design.md) |
| DEMO-UI-003 | Floating Alert Window | `DemoFloatingWindowAct` | [demo_floating_alert_window_design.md](docs/demo_floating_alert_window_design.md) |
| DEMO-UI-004 | Table Layout | `DemoTableAct` | [demo_table_layout_design.md](docs/demo_table_layout_design.md) |
| DEMO-UI-005 | Material Widget | `MaterialDemoAct` | [demo_material_widget_design.md](docs/demo_material_widget_design.md) |
| DEMO-UI-006 | Data Binding | `DemoBindingAct` | [demo_binding_design.md](docs/demo_binding_design.md) |
| DEMO-UI-007 | Compose UI | `DemoComposeAct` | [demo_compose_ui_design.md](docs/demo_compose_ui_design.md) |
| DEMO-UI-008 | Flow Lab | `FlowLabActivity` | [demo_flow_design.md](docs/demo_flow_design.md) |
| DEMO-UI-009 | Paging 3 Lab | `PagingLabActivity` | [demo_page_3_design.md](docs/demo_page_3_design.md) |
| DEMO-UI-010 | Navigation | `DemoNavigationAct` | [demo_navigation_design.md](docs/demo_navigation_design.md) |
| DEMO-UI-011 | Graphics | `DemoGraphicsAct` | [demo_graphics_design.md](docs/demo_graphics_design.md) |

### Storage (`STO`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-STO-001 | File Explore | `FileExploreAct` | [demo_file_explore_design.md](docs/demo_file_explore_design.md) |
| DEMO-STO-002 | Database ContentProvider | `DemoDatabaseAct` | [demo_database_design.md](docs/demo_database_design.md) |
| DEMO-STO-003 | Room Database | `DemoRoomAct` | [demo_room_database_design.md](docs/demo_room_database_design.md) |
| DEMO-STO-004 | USB Device Storage | `DemoUsbActivity` | [demo_usb_device_design.md](docs/demo_usb_device_design.md) |
| DEMO-STO-005 | DataStore Java | `DataStoreDemoAct` | [demo_datastore_design.md](docs/demo_datastore_design.md) |
| DEMO-STO-006 | DataStore Kotlin | `DataStoreDemoAct` | [demo_datastore_koltlin_design.md](docs/demo_datastore_koltlin_design.md) |

### IPC (`IPC`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-IPC-001 | Share Provide Action | `DemoShareProvideAct` | [demo_share_provide_action_design.md](docs/demo_share_provide_action_design.md) |
| DEMO-IPC-002 | Hello JNI | `DemoJniAct` | [demo_hello_jni_design.md](docs/demo_hello_jni_design.md) |
| DEMO-IPC-003 | Binder Call | `DemoBinderAct` | [demo_binder_call_design.md](docs/demo_binder_call_design.md) |

### Network (`NET`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-NET-001 | WiFi | `DemoWifiAct2` | [demo_wifi_design.md](docs/demo_wifi_design.md) |
| DEMO-NET-002 | Retrofit Coroutine | `DemoRetrofitCoroutineAct` | [demo_retrofit_coroutine_design.md](docs/demo_retrofit_coroutine_design.md) |

### AI / Machine Learning (`AI`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-AI-001 | TensorFlow Lite | `TFLiteActivity` | [demo_tflite_design.md](docs/demo_tflite_design.md) |
| DEMO-AI-002 | ML Kit | `MLKitActivity` | [demo_mlkit_design.md](docs/demo_mlkit_design.md) |

### Dynamic Delivery (`DYN`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-DYN-001 | Dynamic Delivery | `DynamicDeliveryActivity` | [demo_dynamic_delivery_design.md](docs/demo_dynamic_delivery_design.md) |

### Performance & Diagnostics (`PER`)

| Design ID | Demo | Entry Activity | Design Document |
| :--- | :--- | :--- | :--- |
| DEMO-PER-001 | LeakCanary Performance | `LeakDemoActivity` | [demo_leakcanary_design.md](docs/demo_leakcanary_design.md) |
| DEMO-PER-002 | Startup Performance | `StartupDemoActivity` | [demo_startup_design.md](docs/demo_startup_design.md) |
| DEMO-PER-003 | Benchmark Performance | `BenchmarkDemoActivity` | [demo_benchmark_design.md](docs/demo_benchmark_design.md) |

---

## 🛠️ 5. Developer Quick Start & Build Guide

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

## 🚀 6. Future Roadmap
* **On-Device Generative AI**: Integrating Gemini Nano via Google AI Edge SDK.
* **Predictive Back Gestures**: System back navigation animations for Android 14+.
* **Health Connect API**: Centralized health and fitness tracking migration.
* **Automated Testing Suite**: Expanding Hilt-based unit tests, Compose UI tests, and Macrobenchmark automation.

---

## 👨‍author 7. Author & License
* **Author**: Adam Chen
* **License**: This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
