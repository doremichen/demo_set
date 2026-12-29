| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-UI-004 |
| **Title** | Table Layout Demo Design Document |
| **Category** | UI |
| **Status** | Approved |

# Table Layout Demo Design Document

This document outlines the architecture, design, and implementation details for the **Table Layout Demo** module (`com.adam.app.demoset.tablelayout`) in DemoApp. The table is used as the board of a Tic-Tac-Toe game against the computer.

---

## 1. Overview

### 1.1 Purpose
Demonstrates `TableLayout` with a playable Tic-Tac-Toe game. The game also shows Clean Architecture, the Chain of Responsibility pattern, and the Builder pattern.

### 1.2 Scope
- Show a 3 x 3 board with `TableLayout` and `TableRow`.
- Let the user (`X`) play against the computer (`O`).
- Detect a win or a tie, mark the winning cells, and start a new game automatically.
- Out of scope: two players, choosing the difficulty, and saving scores.

### 1.3 Learning Objectives
- Build a grid with `TableLayout`.
- Update each cell with a Binding Adapter instead of code in the Activity.
- Split the computer strategy into a chain of small handlers.
- Collect use cases in an enum, as defined by `RULE-PAT-01`.

### 1.4 References
- [TableLayout](https://developer.android.com/reference/android/widget/TableLayout)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Start a new game when the screen opens.
- **FR-02**: Place an `X` when the user taps an empty cell.
- **FR-03**: Let the computer place an `O` directly after a valid move of the user.
- **FR-04**: Show a message when the game starts, is won, or ends in a tie.
- **FR-05**: Highlight the three winning cells.
- **FR-06**: Reject a tap on a used cell or after the end of the game, and show a toast.
- **FR-07**: Start a new game 3 seconds after the end.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the game rules free of Android classes (`TicTacToeGame`).
- **NFR-02**: Keep the current game across configuration changes.
- **NFR-03**: Allow new strategy steps without changing the existing handlers.

### 2.3 Use Cases
All use cases are constants of `TicTacToeUseCases`:
- **UC-01**: Start New Game (`START_NEW_GAME`)
- **UC-02**: Make Move (`MAKE_MOVE`)
- **UC-03**: Computer Move (`COMPUTER_MOVE`)
- **UC-04**: Read Game State (`GET_BOARD`, `GET_MESSAGE`, `GET_WINNING_CELLS`, `IS_GAME_OVER`)

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoTableAct` and `TicTacToeViewModel`. The layout binds each cell to the board.
- **Domain**: `TicTacToeUseCase` (facade), `TicTacToeUseCases` (enum), `GameRepository` (interface), and `TicTacToeGame` (rules).
- **Data**: `GameRepositoryImpl` (singleton) holds the game and its `LiveData`.
- **Patterns**: `MoveHandler` and its subclasses form the chain. `MoveChainBuilder` builds it for a difficulty.
- Hilt binds the Repository in `GameModule`.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoTableAct and layout"] --> VM["TicTacToeViewModel"]
    VM --> Facade["TicTacToeUseCase"]
    Facade --> Cases["TicTacToeUseCases"]
    Cases --> Repo["GameRepository"]
    Impl["GameRepositoryImpl"] -.->|implements| Repo
    Impl --> Game["TicTacToeGame"]
    Cases --> Builder["MoveChainBuilder"]
    Builder --> Chain["Center, Corner, Edge handlers"]
    Chain --> Game
    VM -->|LiveData| Adapter["UIBindingAdapters"]
    Adapter --> Cell["Board buttons"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class TicTacToeViewModel {
        -Context mContext
        -TicTacToeUseCase mUseCase
        +getBoardLiveData() LiveData
        +getMessageLiveData() LiveData
        +getWinningCellsLiveData() LiveData
        +startNewGame()
        +playerMove(int index)
        -computerMove()
        -resetLater()
    }
    class TicTacToeUseCase {
        -GameRepository mRepository
        +startNewGame(String msg)
        +makeMove(int index, char player, String winMessage, String tieMessage) boolean
        +computerMove(String winMessage, String tieMessage)
        +isGameOver() boolean
    }
    class TicTacToeUseCases {
        <<enumeration>>
        START_NEW_GAME
        MAKE_MOVE
        COMPUTER_MOVE
        GET_BOARD
        GET_MESSAGE
        GET_WINNING_CELLS
        IS_GAME_OVER
        +execute(GameRepository repository, Object[] args)*
    }
    class GameRepository {
        <<interface>>
        +getBoard() LiveData
        +getMessage() LiveData
        +getWinningCells() LiveData
        +resetGame()
        +makeMove(int index, char player) boolean
        +findWinningMove(char player) int
        +checkWin(char player) boolean
        +getGameEngine() TicTacToeGame
    }
    class GameRepositoryImpl {
        -TicTacToeGame mGame
        -MutableLiveData mBoardLiveData
        -MutableLiveData mMessageLiveData
        -MutableLiveData mWinningCellsLiveData
        -boolean mIsGameOver
    }
    class TicTacToeGame {
        -char[] mBoard
        -List mWinningIndices
        +reset()
        +setCell(int index, char mark) boolean
        +checkWin(char mark) boolean
        +findWinningMove(char mark) int
        +isFull() boolean
    }
    class MoveChainBuilder {
        -List mHandlers
        +forDifficulty(Difficulty difficulty)$ MoveChainBuilder
        +addHandler(MoveHandler handler) MoveChainBuilder
        +build() MoveHandler
    }
    class MoveHandler {
        <<abstract>>
        #MoveHandler mNext
        +setNext(MoveHandler next) MoveHandler
        +handle(TicTacToeGame model) int
        #findMove(TicTacToeGame model)* int
    }
    class CenterMoveHandler
    class CornerMoveHandler
    class EdgeMoveHandler
    TicTacToeViewModel --> TicTacToeUseCase : runs use cases
    TicTacToeUseCase ..> TicTacToeUseCases : delegates
    TicTacToeUseCase --> GameRepository : passes to use cases
    GameRepositoryImpl ..|> GameRepository : implements
    GameRepositoryImpl *-- TicTacToeGame : owns
    TicTacToeUseCases ..> MoveChainBuilder : builds the chain
    MoveChainBuilder --> MoveHandler : links
    MoveHandler <|-- CenterMoveHandler
    MoveHandler <|-- CornerMoveHandler
    MoveHandler <|-- EdgeMoveHandler
```

### 3.4 Interaction Design
```mermaid
sequenceDiagram
    actor User
    participant VM as TicTacToeViewModel
    participant UC as TicTacToeUseCases
    participant Repo as GameRepository
    participant Chain as MoveHandler
    User->>VM: playerMove(index)
    VM->>UC: MAKE_MOVE
    UC->>Repo: makeMove(), checkWin()
    Repo-->>User: board LiveData updates the cells
    alt game is not over
        VM->>UC: COMPUTER_MOVE
        UC->>Repo: findWinningMove(PLAYER), then COMPUTER
        opt no such move
            UC->>Chain: handle(game)
            Chain-->>UC: cell index
        end
        UC->>Repo: makeMove(), checkWin()
    end
    opt game is over
        VM->>VM: startNewGame() after 3 seconds
    end
```

### 3.5 State Management
- `GameRepositoryImpl` is the only source of truth. It publishes the board, the message, and the winning cells with `LiveData`.
- A game is over after a win or when the board is full. Then all moves are rejected until the next reset.
- The Repository is a singleton, but each new `TicTacToeViewModel` starts a new game. So an unfinished game survives a configuration change, but not closing the screen.

### 3.6 Data Design
- The board is a `char` array with 9 cells, numbered row by row from 0 to 8. `X` is the user, `O` is the computer, and `\0` is empty.
- Winning lines are fixed index patterns: 3 rows, 3 columns, and 2 diagonals.
- `getBoard()` returns a copy, so observers cannot change the game.
- No data is saved.

---

## 4. Implementation Details

### 4.1 Key Components
- **`DemoTableAct`**: Sets up the binding, and also shows each game message as a toast.
- **`TicTacToeViewModel`**: Loads the texts, runs the moves, and restarts the game.
- **`UIBindingAdapters`**: Shared class in package `utils`. The adapter for `board`, `cellIndex`, and `winningCells` draws one cell: blue `X`, red `O`, and a yellow background for winning cells.
- **Computer move**, in this order:
  1. Block the user if the user has two in a line.
  2. Complete an own line.
  3. Ask the chain: center, then a random free corner, then a random free edge.
- **`MoveChainBuilder`**: Supports `EASY`, `MEDIUM`, and `HARD`. The demo always uses `HARD`.

### 4.2 Android APIs Used
- `TableLayout` and `TableRow`
- Data Binding with a multi-attribute `@BindingAdapter`
- `ViewModel` and `LiveData`
- `Handler.postDelayed()`
- Hilt (`@HiltViewModel`, `@Binds`)

### 4.3 Permissions & Configuration
- No permissions are needed.
- The Activity is declared with `exported="true"`.

### 4.4 Lifecycle Handling
- The ViewModel starts the first game in its constructor.
- The restart is a delayed task on the main thread. It is not canceled when the ViewModel is cleared.
- The ViewModel uses the application context, so it does not keep the Activity.

### 4.5 Error Handling
- `MAKE_MOVE` returns `false` for a used cell or a finished game. The ViewModel then shows a toast.
- The Binding Adapter clears a cell if the board is null or the index is out of range.

---

## 5. Verification

### 5.1 Test Scenarios
The module has no automated tests yet. Manual checks:
1. Open the screen.
2. Tap an empty cell.
3. Tap a used cell.
4. Get two in a line with a free third cell.
5. Play until someone wins or the board is full.
6. Wait 3 seconds after the end.

### 5.2 Expected Results
1. The board is empty, and the start message is shown.
2. An `X` appears, followed by an `O`.
3. The board does not change, and a toast is shown.
4. The computer blocks the line.
5. The result is shown. After a win, the three cells are yellow.
6. A new game starts.

### 5.3 Known Limitations
- The computer blocks before it checks its own winning move, so it can miss a win.
- The user always starts the game.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [Data Binding Library](https://developer.android.com/topic/libraries/data-binding)
- [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
