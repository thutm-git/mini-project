package com.codegym.taskflow.view;

import com.codegym.taskflow.exception.DataAccessException;
import com.codegym.taskflow.exception.InvalidStatusTransitionException;
import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.service.TaskService;
import com.codegym.taskflow.util.DateUtil;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleMenu {
    private final TaskService taskService;
    private final Scanner scanner;

    public ConsoleMenu(TaskService taskService) {
        this.taskService = taskService;
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Chọn chức năng: ");
            try {
                running = handleChoice(choice);
            } catch (TaskNotFoundException | InvalidStatusTransitionException
                    | IllegalArgumentException | DateTimeParseException | DataAccessException e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n===== TASKFLOW =====");
        System.out.println("1. Xem bảng Kanban");
        System.out.println("2. Thêm công việc");
        System.out.println("3. Cập nhật công việc");
        System.out.println("4. Chuyển trạng thái");
        System.out.println("5. Xóa công việc");
        System.out.println("6. Tìm kiếm");
        System.out.println("7. Sắp xếp");
        System.out.println("8. Thống kê / Báo cáo");
        System.out.println("0. Thoát");
    }

    private boolean handleChoice(String choice) {
        switch (choice) {
            case "1":
                showKanbanBoard();
                return true;
            case "2":
                handleAddTask();
                return true;
            case "3":
                handleUpdateTask();
                return true;
            case "4":
                handleChangeStatus();
                return true;
            case "5":
                handleDeleteTask();
                return true;
            case "6":
                handleSearch();
                return true;
            case "7":
                handleSort();
                return true;
            case "8":
                handleStatisticsAndTags();
                return true;
            case "0":
                System.out.println("Tạm biệt!");
                return false;
            default:
                System.out.println("Lựa chọn không hợp lệ. Vui lòng nhập số từ 0 đến 8.");
                return true;
        }
    }

    private void showKanbanBoard() {
        System.out.println("\n===== BẢNG KANBAN =====");
        printStatusColumn(Status.TODO);
        printStatusColumn(Status.IN_PROGRESS);
        printStatusColumn(Status.DONE);
    }

    private void printStatusColumn(Status status) {
        List<Task> tasks = taskService.getTasksByStatus(status);
        System.out.println("\n--- " + status + " (" + tasks.size() + ") ---");
        if (tasks.isEmpty()) {
            System.out.println("  (trống)");
            return;
        }
        for (Task task : tasks) {
            System.out.println("  - " + task);
        }
    }

    private void handleAddTask() {
        String type = readLine("Loại công việc (1 - Thường, 2 - Checklist): ");
        if (!type.equals("1") && !type.equals("2")) {
            System.out.println("Loại công việc không hợp lệ. Vui lòng chọn 1 hoặc 2.");
            return;
        }
        String title = readLine("Tiêu đề: ");
        String description = readLine("Mô tả: ");
        Priority priority = readPriority(false);
        LocalDate deadline = readDate(false);
        List<String> tags = parseSemicolonList(readLine("Nhãn (cách nhau bằng dấu ;): "));

        Task created;
        if (type.equals("1")) {
            created = taskService.addSimpleTask(title, description, priority, deadline, tags);
        } else {
            List<String> steps = readChecklistSteps();
            created = taskService.addChecklistTask(title, description, priority, deadline, tags, steps);
        }
        System.out.println("Đã thêm công việc: " + created);
    }

    private void handleUpdateTask() {
        String id = readLine("Nhập mã công việc cần sửa: ");
        Task current = taskService.findById(id);
        System.out.println("Đang sửa: " + current);
        System.out.println("(Nhấn Enter để giữ nguyên giá trị cũ)");

        String newTitle = readLine("Tiêu đề mới: ");
        String newDescription = readLine("Mô tả mới: ");
        Priority newPriority = readPriority(true);
        LocalDate newDeadline = readDate(true);

        taskService.updateTask(id, newTitle, newDescription, newPriority, newDeadline);
        System.out.println("Đã cập nhật công việc " + current.getId() + ".");
    }

    private void handleChangeStatus() {
        String id = readLine("Nhập mã công việc cần chuyển trạng thái: ");
        taskService.changeStatus(id);
        Task updated = taskService.findById(id);
        System.out.println("Đã chuyển " + updated.getId() + " sang trạng thái " + updated.getStatus() + ".");
    }

    private void handleDeleteTask() {
        String id = readLine("Nhập mã công việc cần xóa: ");
        Task task = taskService.findById(id);
        String confirm = readLine("Bạn có chắc muốn xóa " + task + " không? (Y/N): ");
        if (confirm.equalsIgnoreCase("Y")) {
            taskService.deleteTask(id);
            System.out.println("Đã xóa công việc " + task.getId() + ".");
        } else {
            System.out.println("Đã hủy thao tác xóa.");
        }
    }

    private void handleSearch() {
        String mode = readLine("Tìm kiếm (1 - Theo mã [nhị phân], 2 - Theo tiêu đề [tuyến tính]): ");
        if (mode.equals("1")) {
            String id = readLine("Nhập mã công việc: ");
            Task found = taskService.searchById(id);
            System.out.println("Kết quả: " + found);
        } else if (mode.equals("2")) {
            String keyword = readLine("Nhập từ khóa tiêu đề: ");
            List<Task> found = taskService.searchByTitle(keyword);
            printTaskList("Kết quả tìm kiếm (" + found.size() + ")", found);
        } else {
            System.out.println("Lựa chọn không hợp lệ.");
        }
    }

    private void handleSort() {
        String criteria = readLine("Sắp xếp theo (1 - Hạn chót tăng dần, 2 - Mức ưu tiên HIGH -> LOW): ");
        Comparator<Task> comparator;
        if (criteria.equals("1")) {
            comparator = Comparator.comparing(Task::getDeadline);
        } else if (criteria.equals("2")) {
            comparator = Comparator.comparing(Task::getPriority).reversed();
        } else {
            System.out.println("Tiêu chí không hợp lệ.");
            return;
        }
        String algo = readLine("Chọn thuật toán (1 - Bubble Sort, 2 - Insertion Sort): ");
        if (!algo.equals("1") && !algo.equals("2")) {
            System.out.println("Thuật toán không hợp lệ.");
            return;
        }
        taskService.sortTasks(comparator, algo.equals("1"));
        printTaskList("Danh sách sau khi sắp xếp", taskService.getAllTasks());
    }

    private void handleStatisticsAndTags() {
        String mode = readLine("Chọn (1 - Thống kê tổng hợp, 2 - Lọc/Gom theo nhãn): ");
        if (mode.equals("1")) {
            showStatistics();
        } else if (mode.equals("2")) {
            showTasksByTag();
        } else {
            System.out.println("Lựa chọn không hợp lệ.");
        }
    }

    private void showStatistics() {
        System.out.println("\n===== THỐNG KÊ =====");
        Map<Status, Integer> byStatus = taskService.getStatistics();
        System.out.println("Theo trạng thái:");
        for (Status status : Status.values()) {
            System.out.println("  - " + status + ": " + byStatus.get(status));
        }
        Map<Priority, Integer> byPriority = taskService.getStatisticsByPriority();
        System.out.println("Theo mức ưu tiên:");
        for (Priority priority : Priority.values()) {
            System.out.println("  - " + priority + ": " + byPriority.get(priority));
        }
        List<Task> overdue = taskService.getOverdueTasks();
        printTaskList("Công việc quá hạn (" + overdue.size() + ")", overdue);
    }

    private void showTasksByTag() {
        Map<String, List<Task>> grouped = taskService.groupByTag();
        if (grouped.isEmpty()) {
            System.out.println("Chưa có công việc nào được gắn nhãn.");
            return;
        }
        String filter = readLine("Nhập tên nhãn cần lọc (nhấn Enter để xem tất cả): ");
        if (!filter.isEmpty()) {
            List<Task> matched = grouped.getOrDefault(filter, new ArrayList<>());
            printTaskList("Nhãn #" + filter + " (" + matched.size() + ")", matched);
            return;
        }
        System.out.println("\n===== CÔNG VIỆC THEO NHÃN =====");
        for (Map.Entry<String, List<Task>> entry : grouped.entrySet()) {
            printTaskList("#" + entry.getKey() + " (" + entry.getValue().size() + ")", entry.getValue());
        }
    }

    private void printTaskList(String title, List<Task> tasks) {
        System.out.println("\n--- " + title + " ---");
        if (tasks.isEmpty()) {
            System.out.println("  (trống)");
            return;
        }
        for (Task task : tasks) {
            System.out.println("  - " + task);
        }
    }

    private List<String> readChecklistSteps() {
        System.out.println("Nhập các bước checklist (nhấn Enter trống để kết thúc):");
        List<String> steps = new ArrayList<>();
        int index = 1;
        while (true) {
            String raw = readLine("  Bước " + index + ": ");
            if (raw.isEmpty()) {
                break;
            }
            if (!raw.startsWith("[ ]") && !raw.startsWith("[x]")) {
                raw = "[ ] " + raw;
            }
            steps.add(raw);
            index++;
        }
        return steps;
    }

    private Priority readPriority(boolean allowEmpty) {
        String prompt = allowEmpty
                ? "Mức ưu tiên mới (LOW/MEDIUM/HIGH, Enter để giữ): "
                : "Mức ưu tiên (LOW/MEDIUM/HIGH): ";
        while (true) {
            String input = readLine(prompt);
            if (allowEmpty && input.isEmpty()) {
                return null;
            }
            try {
                return Priority.valueOf(input.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Mức ưu tiên không hợp lệ. Chỉ nhập LOW, MEDIUM hoặc HIGH.");
            }
        }
    }

    private LocalDate readDate(boolean allowEmpty) {
        String prompt = allowEmpty
                ? "Hạn chót mới (dd/MM/yyyy, Enter để giữ): "
                : "Hạn chót (dd/MM/yyyy): ";
        while (true) {
            String input = readLine(prompt);
            if (allowEmpty && input.isEmpty()) {
                return null;
            }
            try {
                return DateUtil.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ. Vui lòng nhập đúng định dạng dd/MM/yyyy.");
            }
        }
    }

    private List<String> parseSemicolonList(String raw) {
        List<String> items = new ArrayList<>();
        if (raw == null || raw.isEmpty()) {
            return items;
        }
        String[] parts = raw.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                items.add(trimmed);
            }
        }
        return items;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
