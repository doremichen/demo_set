| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-IPC-002 |
| **Title** | Hello JNI Demo Design Document |
| **Category** | IPC |
| **Status** | Approved |

# Hello JNI Demo Design Document

This document outlines the architecture, design, and implementation details for the **Hello JNI Demo** module (`com.adam.app.demoset.jnidemo`) in DemoApp.

---

## 1. Overview
Demonstrates Java Native Interface (JNI) integration and native C++ method invocation.

---

## 2. Requirements
- **FR-01**: Invoke native C++ functions from Java/Kotlin code via `System.loadLibrary`.

---

## 3. Design
```mermaid
graph TD
    UI["DemoJniAct"] --> VM["JNIViewModel"]
    VM --> UseCase["JniUseCase"]
    UseCase --> Repo["JniRepositoryImpl"]
    Repo --> Native["NativeUtils (C++)"]
```

```mermaid
classDiagram
    class DemoJniAct
    class JNIViewModel
    class JniUseCase
    class NativeUtils
    DemoJniAct --> JNIViewModel
    JNIViewModel --> JniUseCase
    JniUseCase --> NativeUtils
```

---

## 4. Implementation
- Uses `native` methods and compiled native libraries (`CMake`).

---

## 5. Verification
- Verify successful string return from native methods.

---

## 6. References
- [JNI Tips Documentation](https://developer.android.com/training/articles/perf-jni)
