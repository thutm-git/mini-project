package com.codegym.taskflow.repository;

import com.codegym.taskflow.model.ChecklistTask;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvTaskRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void findAll_whenFileDoesNotExist_createsFileWithHeaderAndReturnsEmpty() throws IOException {
        Path dataFile = tempDir.resolve("nested/tasks.csv");
        Path logFile = tempDir.resolve("nested/error.log");
        CsvTaskRepository repository = new CsvTaskRepository(dataFile.toString(), logFile.toString());

        List<Task> tasks = repository.findAll();

        assertTrue(tasks.isEmpty());
        assertTrue(Files.exists(dataFile));
        List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("id,type,title"));
    }

    @Test
    void saveAllThenFindAll_keepsVietnameseAndCommaDataUnchanged() {
        String dataPath = tempDir.resolve("tasks.csv").toString();
        String logPath = tempDir.resolve("error.log").toString();
        CsvTaskRepository repository = new CsvTaskRepository(dataPath, logPath);

        Task task = new SimpleTask("T001", "Ôn tập, IO", "Bài 21, tiếng Việt", Priority.HIGH,
                LocalDate.of(2026, 12, 8), Status.TODO, List.of("java", "io"));
        repository.saveAll(List.of(task));

        List<Task> loaded = repository.findAll();

        assertEquals(1, loaded.size());
        assertEquals("Ôn tập, IO", loaded.get(0).getTitle());
        assertEquals("Bài 21, tiếng Việt", loaded.get(0).getDescription());
        assertEquals(List.of("java", "io"), loaded.get(0).getTags());
    }

    @Test
    void saveAllThenFindAll_preservesChecklistStepsAndProgress() {
        String dataPath = tempDir.resolve("tasks.csv").toString();
        String logPath = tempDir.resolve("error.log").toString();
        CsvTaskRepository repository = new CsvTaskRepository(dataPath, logPath);

        Task checklist = new ChecklistTask("T002", "Làm mini project", "Tuần này", Priority.MEDIUM,
                LocalDate.of(2026, 12, 20), Status.IN_PROGRESS, List.of("project"),
                List.of("[x] Thiết kế", "[ ] Viết test"));
        repository.saveAll(List.of(checklist));

        List<Task> loaded = repository.findAll();

        assertEquals(1, loaded.size());
        assertInstanceOf(ChecklistTask.class, loaded.get(0));
        assertEquals(50, loaded.get(0).getProgress());
        assertEquals(List.of("[x] Thiết kế", "[ ] Viết test"), ((ChecklistTask) loaded.get(0)).getSteps());
    }

    @Test
    void findAll_skipsInvalidAndDuplicateLinesAndWritesErrorLog() throws IOException {
        Path dataFile = tempDir.resolve("tasks.csv");
        Path logFile = tempDir.resolve("error.log");
        String csvContent = String.join("\n",
                "id,type,title,description,priority,deadline,status,tags,steps",
                "T001,SIMPLE,Hợp lệ,Mô tả,HIGH,10/12/2026,TODO,java,",
                "T002,SIMPLE,Ngày sai,Mô tả,HIGH,32/13/2026,TODO,error,",
                "T001,SIMPLE,Trùng mã,Mô tả,LOW,12/12/2026,TODO,error,",
                "T003,SIMPLE,Thiếu cột");
        Files.writeString(dataFile, csvContent, StandardCharsets.UTF_8);

        CsvTaskRepository repository = new CsvTaskRepository(dataFile.toString(), logFile.toString());
        List<Task> loaded = repository.findAll();

        assertEquals(1, loaded.size());
        assertEquals("T001", loaded.get(0).getId());
        assertTrue(Files.exists(logFile));
        List<String> errorLines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
        assertEquals(3, errorLines.size());
        assertTrue(errorLines.get(0).startsWith("Dòng 3:"));
        assertTrue(errorLines.get(1).startsWith("Dòng 4:"));
        assertTrue(errorLines.get(2).startsWith("Dòng 5:"));
    }
}
