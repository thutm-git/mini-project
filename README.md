# TaskFlow – Mini Project

## Sơ đồ lớp (Class Diagram)

```mermaid
classDiagram
    class Status {
        <<enumeration>>
        TODO
        IN_PROGRESS
        DONE
    }

    class Priority {
        <<enumeration>>
        LOW
        MEDIUM
        HIGH
    }

    class Task {
        <<abstract>>
        -nextNumber : int$
        -id : String
        -title : String
        -description : String
        -priority : Priority
        -deadline : LocalDate
        -status : Status
        -tags : List~String~
        +generateId()$ String
        +getProgress()* int
        +getType()* String
        #stepsToCsv()* String
        +toCsv() String
        +moveToNextStatus() void
        +toString() String
    }

    class SimpleTask {
        +getProgress() int
        +getType() String
        #stepsToCsv() String
    }

    class ChecklistTask {
        -steps : List~String~
        +getProgress() int
        +getType() String
        #stepsToCsv() String
    }

    class TaskRepository {
        <<interface>>
        +findAll() List~Task~
        +saveAll(tasks : List~Task~) void
    }

    class CsvTaskRepository {
        -HEADER : String$
        -dataFile : File
        -errorLogFile : File
        +findAll() List~Task~
        +saveAll(tasks : List~Task~) void
        -writeFile(tasks : List~Task~) void
    }

    class TaskService {
        -repository : TaskRepository
        -tasks : List~Task~
        +getAllTasks() List~Task~
        +getTasksByStatus(status : Status) List~Task~
        +addTask(...) void
        +updateTask(...) void
        +deleteTask(id : String) void
        +changeStatus(id : String) void
        +searchById(id : String) Task
        +searchByTitle(keyword : String) List~Task~
        +sortTasks(...) void
        +getStatistics() Map~Status, Integer~
        +groupByTag() Map~String, List~
    }

    class ConsoleMenu {
        -taskService : TaskService
        -scanner : Scanner
        +start() void
    }

    class SortUtil~T~ {
        +bubbleSort(list : List~T~, comparator : Comparator~T~)$ void
        +insertionSort(list : List~T~, comparator : Comparator~T~)$ void
    }

    class SearchUtil {
        +binarySearchById(tasks : List~Task~, id : String)$ int
        +linearSearchByTitle(tasks : List~Task~, keyword : String)$ List~Task~
    }

    class DateUtil {
        +parse(text : String)$ LocalDate
        +format(date : LocalDate)$ String
    }

    class CsvUtil {
        +parseLine(line : String)$ List~String~
        +escape(value : String)$ String
    }

    class TaskParser {
        +fromCsv(fields : List~String~)$ Task
    }

    class TaskNotFoundException {
        <<exception>>
    }

    class InvalidStatusTransitionException {
        <<exception>>
    }

    class DataAccessException {
        <<exception>>
    }

    Task <|-- SimpleTask : extends
    Task <|-- ChecklistTask : extends
    TaskRepository <|.. CsvTaskRepository : implements

    Task --> Priority
    Task --> Status
    Task ..> CsvUtil

    TaskService --> TaskRepository
    TaskService --> Task
    TaskService ..> SortUtil
    TaskService ..> SearchUtil
    TaskService ..> TaskNotFoundException
    TaskService ..> InvalidStatusTransitionException

    CsvTaskRepository ..> TaskParser
    CsvTaskRepository ..> CsvUtil
    CsvTaskRepository ..> DataAccessException
    TaskParser ..> DateUtil

    ConsoleMenu --> TaskService
```