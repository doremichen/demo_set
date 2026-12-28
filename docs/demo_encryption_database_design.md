| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SEC-002 |
| **Title** | Encryption Database Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Encryption Database Demo Design Document

This document outlines the architecture, design, and implementation details for the **Encryption Database Demo** module (`com.adam.app.demoset.encryption.database`) in DemoApp.

---

## 1. Overview
Demonstrates field-level and full database encryption using SQLCipher and Android Keystore.

---

## 2. Requirements
- **FR-01**: Encrypt and decrypt sensitive database records securely.

---

## 3. Design
```mermaid
graph TD
    UI["DemoEncryptionAct"] --> VM["FieldLevelEncryptionViewModel"]
    VM --> Repo["FieldLevelEncryptionRepository"]
    Repo --> Manager["CryptoManager"]
```

```mermaid
classDiagram
    class DemoEncryptionAct
    class FieldLevelEncryptionViewModel
    class FieldLevelEncryptionRepository
    class CryptoManager
    DemoEncryptionAct --> FieldLevelEncryptionViewModel
    FieldLevelEncryptionViewModel --> FieldLevelEncryptionRepository
    FieldLevelEncryptionRepository --> CryptoManager
```

---

## 4. Implementation
- Uses Android Keystore and cryptographic ciphers.

---

## 5. Verification
- Verify encrypted storage and successful decryption on read.

---

## 6. References
- [Android Keystore System](https://developer.android.com/training/articles/keystore)
