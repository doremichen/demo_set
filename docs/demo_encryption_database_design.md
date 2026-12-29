| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SEC-002 |
| **Title** | Encryption Database Demo Design Document |
| **Category** | Security |
| **Status** | Approved |

# Encryption Database Demo Design Document

This document outlines the architecture, design, and implementation details for the **Encryption Database Demo** module (`com.adam.app.demoset.encryption.database`) in DemoApp. One screen compares two ways to protect a Room database: encrypting a single column, and encrypting the whole file.

---

## 1. Overview

### 1.1 Purpose
Demonstrates field-level encryption with Android Keystore and full database encryption with SQLCipher, side by side.

### 1.2 Scope
- **Field-level**: Encrypt one column with an AES key in Android Keystore. The rest of the database stays readable.
- **Full database**: Encrypt the whole database file with SQLCipher.
- Add items to each database and list them.
- Out of scope: secure passphrase management, key rotation, and encrypted preferences (see [demo_encrypted_prefs_design.md](demo_encrypted_prefs_design.md)).

### 1.3 Learning Objectives
- Create and use an AES key that never leaves Android Keystore.
- Encrypt with AES-GCM, and store the initialization vector (IV) with the data.
- Connect SQLCipher to Room with `SupportOpenHelperFactory`.
- Compare what each approach protects.

### 1.4 References
- [Android Keystore System](https://developer.android.com/privacy-and-security/keystore)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Encrypt the sensitive data of a field-level item before saving it.
- **FR-02**: List the field-level items with the alias, the encrypted data, and the decrypted data.
- **FR-03**: Save an item to the SQLCipher database, and list its items.
- **FR-04**: Save only when both the alias and the data are filled in.

### 2.2 Non-Functional Requirements
- **NFR-01**: The Keystore key cannot be read by the app or exported.
- **NFR-02**: Use a new IV for each encryption.
- **NFR-03**: Write to the databases outside the main thread.
- **NFR-04**: Update the lists automatically when the data changes.

### 2.3 Use Cases
- **UC-01**: Save and Show Field-Level Item (`FieldLevelEncryptionViewModel`)
- **UC-02**: Save and Show Full Database Item (`FullDbEncryptionViewModel`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoEncryptionAct` with one ViewModel and one list adapter for each approach, connected by Data Binding.
- **Data**: Each approach has its own Repository, DAO, entity, and Room database.
- **Crypto**: `CryptoManager` encrypts and decrypts the field-level data. The full database approach needs no such class, because SQLCipher works below Room.
- The ViewModels create their repositories directly. The module has no Domain layer and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoEncryptionAct"] --> FVM["FieldLevelEncryptionViewModel"]
    UI --> DVM["FullDbEncryptionViewModel"]
    FVM -->|encrypt, decrypt| Crypto["CryptoManager"]
    Crypto --> KS["Android Keystore"]
    FVM --> FRepo["FieldLevelEncryptionRepository"]
    FRepo --> FDB["Room: encryption_database"]
    DVM -->|passphrase| DRepo["FullDbEncryptionRepository"]
    DRepo --> DDB["Room: full_encryption_database"]
    DDB --> SC["SQLCipher"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoEncryptionAct {
        -FieldLevelEncryptionViewModel mFieldViewModel
        -FullDbEncryptionViewModel mFullViewModel
        -ActivityDemoEncryptionBinding mBinding
        -setupRecyclerViews()
    }
    class FieldLevelEncryptionViewModel {
        +MutableLiveData mAliasInput
        +MutableLiveData mDataInput
        +getAllItems() LiveData
        +onSaveClick()
        +deleteAll()
        -encryptAndInsert(String alias, String plainText)
    }
    class CryptoManager {
        -KeyStore mKeyStore
        +encrypt(String text) EncryptedData
        +decrypt(String encryptedText, String iv) String
        -getOrCreateKey() SecretKey
    }
    class EncryptedData {
        +String data
        +String iv
    }
    class FieldLevelEncryptionRepository {
        +getAllItems() LiveData
        +insert(FieldLevelEncryptionItem item)
        +deleteAll()
    }
    class FieldLevelEncryptionDatabase {
        <<abstract>>
        +getDatabase(Context context)$ FieldLevelEncryptionDatabase
        +fieldLevelEncryptionDao()* FieldLevelEncryptionDao
    }
    class FieldLevelEncryptionDao {
        <<interface>>
    }
    class FieldLevelEncryptionItem {
        -int mId
        -String mAlias
        -String mEncryptedData
        -String mIv
        -String mDecryptedData
    }
    class FullDbEncryptionViewModel {
        +MutableLiveData mAliasInput
        +MutableLiveData mDataInput
        +getAllItems() LiveData
        +onSaveClick()
        +deleteAll()
        -insert(String alias, String secretInfo)
    }
    class FullDbEncryptionRepository {
        +getAllItems() LiveData
        +insert(FullDbEncryptionItem item)
        +deleteAll()
    }
    class FullDbEncryptionDatabase {
        <<abstract>>
        +getDatabase(Context context, byte[] passphrase)$ FullDbEncryptionDatabase
        +fullDbEncryptionDao()* FullDbEncryptionDao
    }
    class FullDbEncryptionDao {
        <<interface>>
    }
    class FullDbEncryptionItem {
        -int mId
        -String mAlias
        -String mSecretInfo
    }

    DemoEncryptionAct --> FieldLevelEncryptionViewModel : observes
    DemoEncryptionAct --> FullDbEncryptionViewModel : observes
    FieldLevelEncryptionViewModel --> CryptoManager : encrypts and decrypts
    FieldLevelEncryptionViewModel --> FieldLevelEncryptionRepository : saves and reads
    CryptoManager --> EncryptedData : returns
    FieldLevelEncryptionRepository --> FieldLevelEncryptionDatabase : opens
    FieldLevelEncryptionRepository --> FieldLevelEncryptionDao : calls
    FieldLevelEncryptionDao --> FieldLevelEncryptionItem : stores
    FullDbEncryptionViewModel --> FullDbEncryptionRepository : saves and reads
    FullDbEncryptionRepository --> FullDbEncryptionDatabase : opens with passphrase
    FullDbEncryptionRepository --> FullDbEncryptionDao : calls
    FullDbEncryptionDao --> FullDbEncryptionItem : stores
```

### 3.4 Interaction Design
1. **Save, Field-Level**: The ViewModel encrypts the data with `CryptoManager`, and the Repository saves the result and its IV on a background thread.
2. **Show, Field-Level**: Room sends the changed list. The ViewModel decrypts each item, and the Activity shows both the encrypted and decrypted text.
3. **Save and Show, Full Database**: The ViewModel saves the plain text through the Repository. SQLCipher encrypts it when writing the file and decrypts it when reading.
4. After a save, the input fields are cleared.

### 3.5 State Design
- **Input state**: The alias and data fields of each section, connected to the ViewModel by two-way binding.
- **List state**: `LiveData` from Room, sorted with the newest item first.

### 3.6 Data Design

| | Field-level | Full database |
| :--- | :--- | :--- |
| Database file | `encryption_database` | `full_encryption_database` |
| Table | `encryption_items` | `full_encryption_items` |
| Columns | `id`, `alias`, `encrypted_data`, `iv` | `id`, `alias`, `secret_info` |
| Encrypted | `encrypted_data` only | The whole file, including table names |
| Key | AES key `encryption_demo_key` in Android Keystore | Passphrase given to SQLCipher |

- The encrypted data and IV are stored as Base64 text.
- The decrypted text is kept only in memory (`@Ignore`).

---

## 4. Implementation

### 4.1 Key Components
- **`DemoEncryptionAct`**: Shows both sections and connects the lists.
- **`CryptoManager`**: Creates the Keystore key, and encrypts and decrypts text.
- **`FieldLevelEncryptionViewModel`**: Encrypts before saving and decrypts after reading.
- **`FullDbEncryptionViewModel`**: Supplies the passphrase, and works with plain text.
- **`FullDbEncryptionDatabase`**: Loads the SQLCipher library and opens the encrypted database.

### 4.2 Android APIs Used
- `java.security.KeyStore` and `android.security.keystore.KeyGenParameterSpec`
- `javax.crypto.Cipher` with `AES/GCM/NoPadding`
- `androidx.room` (Room)
- `net.zetetic.database.sqlcipher.SupportOpenHelperFactory` (SQLCipher for Android)

### 4.3 Permissions & Configuration
- No permission is needed.
- The `sqlcipher-android` library is added in `app/build.gradle`.

### 4.4 Lifecycle Management
- Each database is a singleton that stays open while the process runs.
- The lists stop updating when the Activity is destroyed, because they are observed with its lifecycle.
- The Keystore key is kept until the app is uninstalled or its data is cleared.

### 4.5 Error Handling
- If encryption fails, `CryptoManager` logs the error and returns null, and nothing is saved.
- If decryption fails, the list shows "Decryption Error" for that item.
- Empty input is ignored.

---

## 5. Verification

### 5.1 Test Scenarios
- Save an item in each section, then close and reopen the app.
- Save with an empty field.
- Copy both database files from a debug build and open them with a SQLite viewer.
- The module has no automated tests yet.

### 5.2 Expected Results
- Both lists show the saved items after the app is reopened.
- In the field-level file, the alias is readable and the data is not.
- The full database file cannot be opened without the passphrase.

### 5.3 Known Limitations
- The SQLCipher passphrase is written in the source code, so the full database section shows only how to use SQLCipher. It is not secure for real data.
- The screen has no button to delete items, although both ViewModels have `deleteAll()`.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [SQLCipher for Android](https://www.zetetic.net/sqlcipher/sqlcipher-for-android/)
- [Room Guide](https://developer.android.com/training/data-storage/room)
