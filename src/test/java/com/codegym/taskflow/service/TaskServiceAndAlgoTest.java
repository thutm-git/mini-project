package com.codegym.taskflow.service;

import com.codegym.taskflow.exception.InvalidStatusTransitionException;
import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.repository.CsvTaskRepository;
import com.codegym.taskflow.util.SearchUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceAndAlgoTest {

    @TempDir
    Path tempDir;

    private CsvTaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        String dataPath = tempDir.resolve("tasks.csv").toString();
        String logPath = tempDir.resolve("error.log").toString();
        repository = new CsvTaskRepository(dataPath, logPath);
        List<Task> seed = List.of(
                new SimpleTask("T003", "Học Java Core", "Buổi 1", Priority.LOW,
                        LocalDate.now().plusDays(10), Status.TODO, List.of("java")),
                new SimpleTask("T001", "Viết Unit Test", "JUnit 5", Priority.HIGH,
                        LocalDate.now().minusDays(2), Status.IN_PROGRESS, List.of("java", "test")),
                new SimpleTask("T002", "Nộp báo cáo", "Cuối tuần", Priority.MEDIUM,
                        LocalDate.now().plusDays(2), Status.DONE, List.of("docs")));
        repository.saveAll(seed);
        service = new TaskService(repository);
    }

    @Test
    void addSimpleTask_persistsNewTaskWithGeneratedId() {
        Task created = service.addSimpleTask("Công việc mới", "Mô tả", Priority.HIGH,
                LocalDate.now().plusDays(5), List.of("work"));

        assertEquals(Status.TODO, created.getStatus());
        assertEquals(4, service.getAllTasks().size());
        assertEquals(4, repository.findAll().size());
    }

    @Test
    void addSimpleTask_pastDeadline_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () ->
                service.addSimpleTask("Quá khứ", "Mô tả", Priority.LOW,
                        LocalDate.now().minusDays(1), List.of()));
    }

    @Test
    void updateTask_emptyFieldsKeepOldValues() {
        LocalDate newDeadline = LocalDate.now().plusDays(15);
        service.updateTask("T003", "Tiêu đề mới", "", null, newDeadline);

        Task updated = service.findById("T003");
        assertEquals("Tiêu đề mới", updated.getTitle());
        assertEquals("Buổi 1", updated.getDescription());
        assertEquals(Priority.LOW, updated.getPriority());
        assertEquals(newDeadline, updated.getDeadline());
    }

    @Test
    void changeStatus_validSequenceAndDoneThrowsException() {
        service.changeStatus("T003");
        assertEquals(Status.IN_PROGRESS, service.findById("T003").getStatus());

        service.changeStatus("T003");
        assertEquals(Status.DONE, service.findById("T003").getStatus());

        assertThrows(InvalidStatusTransitionException.class, () -> service.changeStatus("T003"));
    }

    @Test
    void findById_unknownId_throwsTaskNotFoundException() {
        assertThrows(TaskNotFoundException.class, () -> service.findById("T999"));
    }

    @Test
    void deleteTask_removesFromMemoryAndFile() {
        service.deleteTask("T002");

        assertEquals(2, service.getAllTasks().size());
        assertEquals(2, repository.findAll().size());
        assertThrows(TaskNotFoundException.class, () -> service.findById("T002"));
    }

    @Test
    void sortTasks_bubbleSortByDeadlineAndInsertionSortByPriority() {
        service.sortTasks(Comparator.comparing(Task::getDeadline), true);
        List<Task> byDeadline = service.getAllTasks();
        assertEquals(List.of("T001", "T002", "T003"),
                byDeadline.stream().map(Task::getId).toList());

        service.sortTasks(Comparator.comparing(Task::getPriority).reversed(), false);
        List<Task> byPriority = service.getAllTasks();
        assertEquals(List.of("T001", "T002", "T003"),
                byPriority.stream().map(Task::getId).toList());
    }

    @Test
    void search_binarySearchByIdAndLinearSearchByTitle() {
        Task found = service.searchById("t002");
        assertEquals("Nộp báo cáo", found.getTitle());
        assertThrows(TaskNotFoundException.class, () -> service.searchById("T999"));

        List<Task> byTitle = service.searchByTitle("unit");
        assertEquals(1, byTitle.size());
        assertEquals("T001", byTitle.get(0).getId());

        service.sortTasks(Comparator.comparing(Task::getId), false);
        int idx = SearchUtil.binarySearchById(service.getAllTasks(), "T002");
        assertEquals(1, idx);
        assertEquals(-1, SearchUtil.binarySearchById(service.getAllTasks(), "T888"));
    }

    @Test
    void statisticsAndGroupByTag_returnAccurateResults() {
        Map<Status, Integer> byStatus = service.getStatistics();
        assertEquals(1, byStatus.get(Status.TODO));
        assertEquals(1, byStatus.get(Status.IN_PROGRESS));
        assertEquals(1, byStatus.get(Status.DONE));

        Map<Priority, Integer> byPriority = service.getStatisticsByPriority();
        assertEquals(1, byPriority.get(Priority.HIGH));
        assertEquals(1, byPriority.get(Priority.MEDIUM));
        assertEquals(1, byPriority.get(Priority.LOW));

        List<Task> overdue = service.getOverdueTasks();
        assertEquals(1, overdue.size());
        assertEquals("T001", overdue.get(0).getId());

        Map<String, List<Task>> grouped = service.groupByTag();
        assertEquals(2, grouped.get("java").size());
        assertEquals(1, grouped.get("test").size());
        assertTrue(grouped.containsKey("docs"));
    }
}
