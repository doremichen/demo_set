| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-PER-003 |
| **Title** | Benchmark Performance Demo Design Document |
| **Category** | Performance & Diagnostics |
| **Status** | Approved |

# Benchmark Performance Demo Design Document

This document outlines the architecture, design, and implementation details for the **Benchmark Performance Demo** module (`com.adam.app.demoset.performance`) in DemoApp.

---

## 1. Overview
Demonstrates performance benchmarking (Jetpack Macrobenchmark / Microbenchmark) and frame metrics collection.

---

## 2. Requirements
- **FR-01**: Collect frame metrics and run performance benchmarks on algorithms/UI.

---

## 3. Design
```mermaid
graph TD
    UI["BenchmarkDemoActivity"] --> VM["BenchmarkViewModel"]
    VM --> UC["RunAlgorithmBenchmarkUseCase"]
    UC --> Collector["AndroidFrameMetricsCollector"]
```

```mermaid
classDiagram
    class BenchmarkDemoActivity
    class BenchmarkViewModel
    class AndroidFrameMetricsCollector
    BenchmarkDemoActivity --> BenchmarkViewModel
    BenchmarkViewModel --> AndroidFrameMetricsCollector
```

---

## 4. Implementation
- Uses `FrameMetrics` API and benchmark collectors.

---

## 5. Verification
- Verify benchmark report generation and display.

---

## 6. References
- [Jetpack Benchmark Library](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
