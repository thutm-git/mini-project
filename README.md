# TaskFlow – Mini Project (Java Console)

Ứng dụng Java Console quản lý công việc cá nhân theo mô hình bảng **Kanban** (`TODO` → `IN_PROGRESS` → `DONE`), lưu trữ dữ liệu bằng file text CSV (`data/tasks.csv`) và ghi nhận dòng dữ liệu lỗi vào `data/error.log`.

---

## 1. Cách chạy chương trình

### Yêu cầu môi trường
* **JDK 21** trở lên
* **Maven 3.9+** (để chạy Unit Test JUnit 5)

### Biên dịch và chạy ứng dụng
Trên Windows (Command Prompt / PowerShell), bật UTF-8 trước khi chạy để hiển thị tiếng Việt có dấu:
```bash
chcp 65001
mvn compile
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dstdin.encoding=UTF-8 -cp target/classes com.codegym.taskflow.Main
```

Hoặc chạy trực tiếp file `src/main/java/com/codegym/taskflow/Main.java` trong IDE (IntelliJ IDEA / VS Code).

### Chạy Unit Test (JUnit 5)
```bash
mvn test
```

---

## 2. Chức năng đã hoàn thành

### Chức năng bắt buộc (F1–F9)
| Mã | Chức năng | Chi tiết cài đặt |
| :-: | :--- | :--- |
| **F1** | Nạp dữ liệu khi khởi động | Đọc `data/tasks.csv` bằng `BufferedReader` (UTF-8); tự tạo thư mục và file nếu chưa tồn tại; bỏ qua dòng lỗi/trùng mã và ghi vào `data/error.log` kèm số dòng, lý do. |
| **F2** | Thêm công việc | Hỗ trợ 2 loại (`SimpleTask` và `ChecklistTask`); tự sinh mã `T001, T002...` bằng biến `static`; kiểm tra tiêu đề không rỗng, hạn chót định dạng `dd/MM/yyyy` nghiêm ngặt và không ở quá khứ. |
| **F3** | Xem bảng Kanban | Hiển thị 3 cột `TODO`, `IN_PROGRESS`, `DONE` kèm phần trăm tiến độ. |
| **F4** | Cập nhật công việc | Sửa tiêu đề, mô tả, mức ưu tiên, hạn chót theo mã; nhấn **Enter** để giữ nguyên giá trị cũ; kiểm tra hạn chót trước khi thay đổi dữ liệu. |
| **F5** | Chuyển trạng thái | Chuyển tuyến tính `TODO → IN_PROGRESS → DONE`; ném ngoại lệ tự định nghĩa `InvalidStatusTransitionException` nếu cố chuyển tiếp từ `DONE`. |
| **F6** | Xóa công việc | Hiển thị thông tin công việc và hỏi xác nhận `(Y/N)` trước khi xóa. |
| **F7** | Tìm kiếm | Tự cài **Tìm nhị phân** (`O(log n)`) theo mã sau khi sắp xếp theo mã; tự cài **Tìm tuyến tính** (`O(n)`) theo từ khóa tiêu đề không phân biệt hoa thường. |
| **F8** | Sắp xếp | Sắp xếp theo hạn chót (tăng dần) và mức ưu tiên (`HIGH → LOW`), cho phép chọn 1 trong 2 thuật toán tự cài đặt bằng generic (`SortUtil`): **Bubble Sort** và **Insertion Sort** (không dùng `Collections.sort` / `List.sort`). |
| **F9** | Lưu dữ liệu | Tự động ghi lại `data/tasks.csv` bằng `BufferedWriter` (UTF-8, `try-with-resources`, xử lý dấu phẩy/ngoặc kép) sau mỗi thao tác thêm/sửa/xóa/chuyển trạng thái. |

### Chức năng nâng cao đã chọn (A1 & A2)
* **A1 – Thống kê tổng hợp:** Đếm số lượng công việc theo trạng thái (`HashMap<Status, Integer>`), theo mức ưu tiên (`HashMap<Priority, Integer>`) và liệt kê danh sách công việc quá hạn (chưa `DONE` và `deadline < hôm nay`).
* **A2 – Lọc & gom nhóm theo nhãn (Tag):** Gom công việc theo tag bằng `TreeMap<String, List<Task>>` (sắp xếp nhãn theo bảng chữ cái, không phân biệt hoa thường), hỗ trợ lọc theo 1 nhãn cụ thể hoặc xem toàn bộ các nhóm nhãn.

---

## 3. Sơ đồ lớp (UML Class Diagram)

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
        -syncNextNumber(id : String)$ void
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
        +getSteps() List~String~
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
        -appendErrors(errors : List~String~) void
        -ensureParentDir(file : File) void
        -parseSingleLine(...) void
    }

    class TaskService {
        -repository : TaskRepository
        -tasks : List~Task~
        +getAllTasks() List~Task~
        +getTasksByStatus(status : Status) List~Task~
        +findById(id : String) Task
        +addSimpleTask(...) Task
        +addChecklistTask(...) Task
        +updateTask(...) void
        +changeStatus(id : String) void
        +deleteTask(id : String) void
        +searchById(id : String) Task
        +searchByTitle(keyword : String) List~Task~
        +sortTasks(comparator : Comparator~Task~, useBubbleSort : boolean) void
        +getStatistics() Map~Status, Integer~
        +getStatisticsByPriority() Map~Priority, Integer~
        +getOverdueTasks() List~Task~
        +groupByTag() Map~String, List~Task~~
        -validateTitleAndDeadline(title : String, deadline : LocalDate) void
        -validatePriority(priority : Priority) void
    }

    class Main {
        -DATA_PATH : String$
        -ERROR_LOG_PATH : String$
        +main(args : String[])$ void
    }

    class ConsoleMenu {
        -taskService : TaskService
        -scanner : Scanner
        +start() void
    }

    class SortUtil {
        +bubbleSort(list : List~T~, comparator : Comparator~T~)$ void
        +insertionSort(list : List~T~, comparator : Comparator~T~)$ void
    }

    class SearchUtil {
        +binarySearchById(tasks : List~Task~, id : String)$ int
        +linearSearchByTitle(tasks : List~Task~, keyword : String)$ List~Task~
    }

    class DateUtil {
        -FORMATTER : DateTimeFormatter$
        +parse(text : String)$ LocalDate
        +format(date : LocalDate)$ String
    }

    class CsvUtil {
        +parseLine(line : String)$ List~String~
        +escape(value : String)$ String
    }

    class TaskParser {
        -COLUMN_COUNT : int$
        +fromCsv(fields : List~String~)$ Task
        -splitBySemicolon(raw : String)$ List~String~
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
    Task ..> DateUtil
    Task ..> InvalidStatusTransitionException

    TaskService --> TaskRepository
    TaskService --> Task
    TaskService ..> SortUtil
    TaskService ..> SearchUtil
    TaskService ..> TaskNotFoundException

    CsvTaskRepository ..> TaskParser
    CsvTaskRepository ..> CsvUtil
    CsvTaskRepository ..> DataAccessException
    TaskParser ..> DateUtil
    TaskParser ..> SimpleTask
    TaskParser ..> ChecklistTask

    Main ..> TaskRepository
    Main ..> CsvTaskRepository
    Main ..> TaskService
    Main ..> ConsoleMenu
    ConsoleMenu --> TaskService
    ConsoleMenu ..> DateUtil
```

---

## 4. Kiểm thử (Unit Test – JUnit 5)

Dự án có **18 test case** JUnit 5 (sử dụng `@TempDir` cho các test liên quan đến file để không ảnh hưởng dữ liệu thật):
* `TaskParserAndCsvUtilTest` (5 test): tách dòng có dấu phẩy/ngoặc kép, parse `SimpleTask` và `ChecklistTask`, tính tiến độ %, thiếu cột và ngày không tồn tại (`31/02/2026`).
* `CsvTaskRepositoryTest` (4 test): tự tạo file/thư mục mới, ghi rồi đọc lại tiếng Việt & dấu phẩy, bảo toàn checklist steps, bỏ qua dòng lỗi/trùng mã và ghi `error.log`.
* `TaskServiceAndAlgoTest` (9 test): thêm/sửa/xóa, giữ giá trị cũ khi bỏ trống trường sửa, hạn chót quá khứ, chuyển trạng thái đúng/sai, tìm mã không có, sắp xếp `Bubble Sort` & `Insertion Sort`, tìm nhị phân & tìm tuyến tính, thống kê (A1) và gom nhóm theo nhãn (A2).

---

## 5. Sử dụng AI

Trong quá trình làm mini project, mình sử dụng AI Coding Assistant để hỗ trợ rà soát thiết kế, debug và kiểm thử theo nguyên tắc hiểu rõ từng dòng code:

1. **Prompt 1 (Kiểm tra sơ đồ & thiết kế):** *"So sánh sơ đồ kiến trúc phân tầng với biểu đồ lớp UML chuẩn và kiểm tra tiến độ các giai đoạn hiện tại."*
   * **Kết quả & quyết định:** Chấp nhận góp ý tách rõ sơ đồ lớp UML chuẩn trong `README.md` (đầy đủ 3 ngăn thuộc tính/phương thức và đúng loại mũi tên kế thừa/triển khai) để khớp với cấu trúc code thực tế.
2. **Prompt 2 (Review & sửa `TaskService` + lỗi UTF-8 trên Windows):** *"Kiểm tra lại các hàm CRUD trong `TaskService` tôi viết và xử lý lỗi hiển thị tiếng Việt trong terminal Windows với Java 21."*
   * **Kết quả & quyết định:** Chấp nhận gợi ý kiểm tra `newDeadline` **trước** khi gọi các setter trong `updateTask()` để tránh sửa dở dang khi gặp ngoại lệ, đồng thời cấu hình `StandardCharsets.UTF_8` cho `System.out` và `chcp 65001` cho terminal thay vì viết lại dữ liệu không dấu.
3. **Prompt 3 (Review Clean Code & viết Unit Test JUnit 5):** *"Review toàn bộ project theo tiêu chí Clean Code (độ dài phương thức ≤ 30 dòng, xử lý ngoại lệ) và đề xuất các test case JUnit 5 với `@TempDir`."*
   * **Kết quả & quyết định:** Rút gọn `ConsoleMenu.handleChoice` bằng enhanced `switch`, bổ sung kiểm tra trùng mã không phân biệt hoa thường trong `CsvTaskRepository`, và bổ sung đủ 18 test case cho 3 nhóm (`CsvUtil/TaskParser`, `CsvTaskRepository`, `TaskService/Util`).