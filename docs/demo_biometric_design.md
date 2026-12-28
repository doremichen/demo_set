| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-004 |
| **Title** | Biometric Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Biometric Demo Design Document

This document outlines the architecture, design, and implementation details for the **Biometric Demo** module (`com.adam.app.demoset.biometric`) in DemoApp.

---

## 1. Overview
Demonstrates user authentication using BiometricPrompt (fingerprint/face recognition).

---

## 2. Requirements
- **FR-01**: Authenticate users via biometric prompts (`BiometricPrompt`).

---

## 3. Design
```mermaid
graph TD
    UI["DemoBiometricAct"] --> VM["BiometricViewModel"]
    VM --> Prompt["BiometricPrompt Manager"]
```

```mermaid
classDiagram
    class DemoBiometricAct
    class BiometricViewModel
    DemoBiometricAct --> BiometricViewModel
```

---

## 4. Implementation
- Uses `BiometricPrompt` and `BiometricManager`.

---

## 5. Verification
- Verify biometric authentication success and failure callbacks.

---

## 6. References
- [Biometric Authentication Guide](https://developer.android.com/training/sign-in/biometric-auth)
