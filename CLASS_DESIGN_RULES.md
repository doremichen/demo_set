# General Class Design & Visualization Rules

This document defines the universal standards for class design and architectural visualization (PlantUML) for Android projects to ensure consistency, maintainability, and clear communication across teams.

---

## 1. Architectural Integrity (Clean Architecture + MVVM)

All class designs must strictly adhere to the following layers and dependency rules (dependencies flow inwards):

### Domain Layer (Core Business Logic)
- **`[RULE-ARCH-01]` Entities**: Pure data models and logic representing business objects. Must have zero dependencies on Android frameworks or other layers.
- **`[RULE-ARCH-02]` Repository Interfaces**: Define contracts for data operations, isolating business logic from data sources.

### Application Layer (Business Processes)
- **`[RULE-ARCH-03]` UseCases**: Orchestrate specific business actions. Should be atomic and follow a standardized execution pattern.
- **`[RULE-ARCH-04]` Domain Services**: Complex logic that involves multiple entities but doesn't belong in the UI or Infrastructure.

### Infrastructure Layer (Technical Implementation)
- **`[RULE-ARCH-05]` Repository Implementations**: Concrete logic for data persistence (Room, SharedPreferences, Retrofit).
- **`[RULE-ARCH-06]` External Framework Wrappers**: Bridges to device-specific APIs (Sensors, Bluetooth, etc.).

### UI (Presentation) Layer
- **`[RULE-ARCH-07]` Views (Activities/Fragments/Composables)**: Dumb components responsible for rendering and user interaction.
- **`[RULE-ARCH-08]` ViewModels**: Maintain UI state and bridge the View with the Application/Domain layer. Must interact **only** with UseCases or Repository Interfaces.

---

## 2. Visualization Standards (PlantUML)

When documenting architecture via `class_design.puml`, follow these formatting rules:

- **Diagram Configuration**:
    - `[RULE-VIZ-01]` Use **Orthogonal Lines** for a clean grid-like structure.
    - `[RULE-VIZ-02]` Set package style to `rectangle`.
    ```puml
    skinparam linetype ortho
    skinparam packageStyle rectangle
    ```
- **Class Content**:
    - `[RULE-VIZ-03]` **Methods**: Always list key **Public Methods (`+`)**. Omit obvious getters/setters unless they carry logic.
    - `[RULE-VIZ-04]` **Members**: List **Private Members (`-`)** only if they clarify critical state or internal dependencies.
- **Relationships**:
    - `[RULE-VIZ-05]` **Explicit Descriptions**: Every relationship line MUST have a description in quotes (e.g., `--> : "Observes state"`).
    - `[RULE-VIZ-06]` **Interface Realization**: Use `..|>` for "implements".
    - `[RULE-VIZ-07]` **Dependency/Association**: Use `-->` for "uses" or "depends on".

---

## 3. Core Design Patterns

### `[RULE-PAT-01]` Highly Cohesive Enum-based UseCase
To maximize cohesion and eliminate `switch-case` clutter, encapsulate execution logic directly within the `Action` Enum using a **generic** abstract method:
```java
public final class ExampleUseCase {
    private final IRepository mRepository;

    public enum Action {
        ACTION_A {
            @Override <T> T handle(IRepository repo, Object data) { 
                return (T) repo.doA(data); 
            }
        };
        // Using <T> here eliminates the need for casting at the execute level
        abstract <T> T handle(IRepository repo, Object data);
    }
    
    public <T> T execute(Action action, Object data) {
        return action.handle(mRepository, data);
    }
}
```

### `[RULE-PAT-02]` Dependency Inversion
- High-level modules (ViewModels/UseCases) must not depend on low-level implementation details (Database/Net).
- Always depend on **Interfaces** defined in the Domain layer.

### `[RULE-PAT-03]` Reactive State Management
- Use `LiveData` or `StateFlow` for persistent state.
- Use `SingleLiveEvent` (or an equivalent Event wrapper) for one-time UI events (Navigation, SnackBar).

---

## 4. Naming & Package Standards

- `[RULE-NAM-01]` **Packages**: Must mirror the architectural layers (e.g., `[root].domain`, `[root].ui.[feature]`).
- **Naming**:
    - `[RULE-NAM-02]` Interfaces: Prefix with `I` (e.g., `IRepository`).
    - `[RULE-NAM-03]` Implementations: Suffix with `Impl` (e.g., `RepositoryImpl`).
    - `[RULE-NAM-04]` ViewModels: Suffix with `ViewModel`.
    - `[RULE-NAM-05]` Activities: Suffix with `Activity`.

---

## 5. Demo Design Document (DDD) & Design ID Standards

For every demo component or system feature introduced in the project, a formal Demo Design Document (DDD) must be maintained.

### `[RULE-DDD-01]` Design ID (`DEMO-ID`) Format
Every demo document must be assigned a unique Design ID following this strict format:
`DEMO-<CATEGORY>-<SEQ>`
- **`<CATEGORY>`**: The architectural or functional domain (e.g., `SYS` for System, `UI` for User Interface, `NET` for Network, `DB` for Database).
- **`<SEQ>`**: A 3-digit zero-padded sequential number (e.g., `001`, `002`).
- *Example*: `DEMO-SYS-001` (HandlerThread Demo).

### `[RULE-DDD-02]` Document Header Structure
Every design document header must be formatted as a Markdown table at the top of the document:
```markdown
| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.0 |
| **ID** | DEMO-SYS-001 |
| **Title** | HandlerThread Demo |
| **Category** | System |
| **Status** | Draft |
```

### `[RULE-DDD-03]` Standardized Document Sections
Every Demo Design Document must follow this 6-section structure, mapping key conceptual goals:

1. **Overview** (`Why was this demo created?`)
   - 1.1 Purpose
   - 1.2 Scope
   - 1.3 Learning Objectives
   - 1.4 References
2. **Requirements** (`What capabilities does this demo showcase?`)
   - 2.1 Functional Requirements
   - 2.2 Non-Functional Requirements
   - 2.3 Use Cases
3. **Design** (`How is it designed to achieve the purpose?`)
   - 3.1 Design Overview
   - 3.2 Architecture
   - 3.3 Class Design
   - 3.4 Interaction Design
   - 3.5 State Design
   - 3.6 Data Design
4. **Implementation** (`What Android technologies and implementation details are involved?`)
   - 4.1 Key Components
   - 4.2 Android APIs
   - 4.3 Permissions & Configuration
   - 4.4 Lifecycle Management
   - 4.5 Error Handling
5. **Verification** (`How to prove the demo works properly?`)
   - 5.1 Test Scenarios
   - 5.2 Expected Results
   - 5.3 Known Limitations
6. **References**

---
*Last Updated: 2026-08-27*
