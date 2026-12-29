| Document Property | Detail |
| :--- | :--- |
| **Version** | V1.1 |
| **ID** | DEMO-SYS-013 |
| **Title** | XML Parser Demo Design Document |
| **Category** | System |
| **Status** | Approved |

# XML Parser Demo Design Document

This document outlines the architecture, design, and implementation details for the **XML Parser Demo** module (`com.adam.app.demoset.xmlparser`) in DemoApp. It parses an XML file bundled in the app and shows the items together with a log of each parsing step.

---

## 1. Overview

### 1.1 Purpose
Demonstrates how to parse XML with `XmlPullParser`, using the Iterator and State patterns to keep the parsing loop simple.

### 1.2 Scope
- Parse the bundled resource `res/xml/xml_demo.xml` into a list of items.
- Show the items in a list, and the parsing events in a log.
- Out of scope: XML from the network, and DOM or SAX parsers.

### 1.3 Learning Objectives
- Read XML events with `XmlPullParser`.
- Wrap the parser in an `Iterator` to hide the event loop.
- Handle each event type in its own state instead of a long `switch`.
- Report progress to a ViewModel through a listener.

### 1.4 References
- [Parse XML Data Guide](https://developer.android.com/develop/connectivity/network-ops/xml)
- Project [CLASS_DESIGN_RULES.md](../CLASS_DESIGN_RULES.md)

---

## 2. Requirements

### 2.1 Functional Requirements
- **FR-01**: Parse each `<item>` element into an `ItemData` with an ID and a name.
- **FR-02**: Show the parsed items in a list.
- **FR-03**: Show each event type and the state that handles it in the log.
- **FR-04**: Return an empty list when no context is given.

### 2.2 Non-Functional Requirements
- **NFR-01**: Keep the items and logs after a configuration change, without parsing again.
- **NFR-02**: Remove the listener when the ViewModel is cleared, to prevent a memory leak.
- **NFR-03**: Ignore event types that have no matching state.

### 2.3 Use Cases
- **UC-01**: Parse and Show XML (`XmlPullParserManager`). It starts when the screen opens, without a button.

---

## 3. Design

### 3.1 Design Overview
- **Presentation**: `DemoXmlParserAct` and `XmlParserViewModel`.
- **Parsing**: `XmlPullParserManager` (singleton) runs the parsing, `XmlEventIterator` supplies the events, and `XmlParsingState` handles them.
- **Model**: `ItemData`.
- The ViewModel calls the manager directly. The module has no Repository or UseCase and does not use Hilt.

### 3.2 Architecture
```mermaid
graph TD
    UI["DemoXmlParserAct"] -->|observes| VM["XmlParserViewModel"]
    VM -->|parse| Manager["XmlPullParserManager"]
    Manager -->|log messages| VM
    Manager --> Iterator["XmlEventIterator"]
    Manager --> State["XmlParsingState"]
    Iterator --> Parser["XmlPullParser"]
    Parser --> File["res/xml/xml_demo.xml"]
    State --> Data["ItemData list"]
```

### 3.3 Class Design
```mermaid
classDiagram
    direction LR
    class DemoXmlParserAct {
        -ActivityDemoXmlParserBinding mBinding
        -LogAdapter mLogAdapter
        -initLogRecycler()
        -updateData(List~ItemData~ dataSet)
        -updateLog(List~String~ logs)
    }
    class XmlParserViewModel {
        -MutableLiveData mLogs
        -MutableLiveData mDataSet
        +getDataSet() LiveData
        +getLogs() LiveData
        +onMessage(String msg)
    }
    class XmlPullParserListener {
        <<interface>>
        +onMessage(String msg)
    }
    class XmlPullParserManager {
        -XmlPullParserListener mListener
        +newInstance()$ XmlPullParserManager
        +setListener(XmlPullParserListener listener)
        +parse(Context context) List~ItemData~
    }
    class XmlEventIterator {
        -XmlPullParser mParser
        -int mEventType
        +hasNext() boolean
        +next() Integer
    }
    class XmlParsingState {
        <<enumeration>>
        START_TAG
        END_TAG
        TEXT
        IGNORE
        +from(int eventType)$ XmlParsingState
        +handle(StateContext stateContext, XmlPullParser parser)*
    }
    class StateContext {
        -List~ItemData~ mList
        -ItemData mCurrentItem
        -String mCurrentText
    }
    class ItemData {
        -int mId
        -String mName
    }
    class XmlItemContent {
        +TAG$ String
        +ID$ String
        +NAME$ String
    }
    class XmlParsingException

    DemoXmlParserAct --> XmlParserViewModel : observes
    XmlPullParserListener <|.. XmlParserViewModel : implements
    XmlParserViewModel --> XmlPullParserManager : starts parsing
    XmlPullParserManager --> XmlPullParserListener : reports to
    XmlPullParserManager --> XmlEventIterator : iterates
    XmlPullParserManager --> XmlParsingState : selects
    XmlParsingState --> StateContext : updates
    XmlParsingState --> XmlItemContent : reads tag names
    StateContext --> ItemData : collects
    XmlEventIterator --> XmlParsingException : throws
```

### 3.4 Interaction Design
1. The screen creates the ViewModel, which sets itself as the listener and calls `parse()`.
2. The iterator advances the parser one event at a time until the end of the document.
3. For each event, `XmlParsingState.from()` selects the state, and `handle()` updates the `StateContext`.
4. The manager reports each event to the ViewModel, which adds it to the log.
5. The Activity observes the item list and the log, and updates both views.

### 3.5 State Design

| State | Event | Action |
| :--- | :--- | :--- |
| `START_TAG` | Start of an element | Creates a new `ItemData` for `<item>` |
| `TEXT` | Text content | Keeps the trimmed text if it is not empty |
| `END_TAG` | End of an element | Sets the ID or name, or adds the finished item to the list |
| `IGNORE` | All others | Does nothing |

### 3.6 Data Design
- Each `<item>` has an `<id>` (integer) and a `<name>` (text).
- The result is kept in the ViewModel only. Nothing is stored.

---

## 4. Implementation

### 4.1 Key Components
- **`XmlPullParserManager`**: Opens the XML resource and runs the parsing loop.
- **`XmlEventIterator`**: Turns the parser into an `Iterator<Integer>`.
- **`XmlParsingState`**: Handles each event type. The nested `StateContext` holds the item being built.
- **`XmlParserViewModel`**: Starts the parsing, and holds the items and logs.
- **`DemoXmlParserAct`**: Shows the items in a `ListView` and the logs in a `RecyclerView`.

### 4.2 Android APIs Used
- `org.xmlpull.v1.XmlPullParser`
- `android.content.res.Resources.getXml()`
- `androidx.lifecycle.AndroidViewModel` and `LiveData`

### 4.3 Permissions & Configuration
- No permission is needed.
- The input file is `res/xml/xml_demo.xml`.

### 4.4 Lifecycle Management
- Parsing runs once, on the main thread, when the ViewModel is created.
- `onCleared()` removes the listener from the singleton manager.

### 4.5 Error Handling
- `XmlEventIterator` wraps `IOException` and `XmlPullParserException` in `XmlParsingException`.
- The manager writes the failure to Logcat and returns the items parsed so far.

---

## 5. Verification

### 5.1 Test Scenarios
- `XmlPullParserManagerTest` (Robolectric) parses the real file, and calls `parse()` with a null context.
- Open the screen and check the list and the log.
- Rotation is locked, so use another configuration change, such as dark mode, to check that the data is kept.

### 5.2 Expected Results
- The list shows the three items of `xml_demo.xml`.
- The log shows the event types and states in order, and scrolls to the last line.

### 5.3 Known Limitations
- The input is one small bundled file, so parsing on the main thread is acceptable for this demo only.
- Open issues are tracked in [action_items.md](action_items.md).

---

## 6. References
- [XmlPullParser Reference](https://developer.android.com/reference/org/xmlpull/v1/XmlPullParser)
- [XmlResourceParser Reference](https://developer.android.com/reference/android/content/res/XmlResourceParser)
