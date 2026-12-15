package com.codegym.taskflow.util;

import com.codegym.taskflow.model.ChecklistTask;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TaskParserAndCsvUtilTest {

    @Test
    void parseLine_withCommaAndEscapedQuotes_preservesFieldContent() {
        String line = "T002,CHECKLIST,\"Mini project, \"\"phần 1\"\"\",Mô tả,MEDIUM,10/12/2026,IN_PROGRESS,project,[x]Vẽ UML";
        List<String> fields = CsvUtil.parseLine(line);

        assertEquals(9, fields.size());
        assertEquals("Mini project, \"phần 1\"", fields.get(2));
        assertEquals("\"Mini project, \"\"phần 1\"\"\"", CsvUtil.escape(fields.get(2)));
    }

    @Test
    void fromCsv_validSimpleTask_returnsSimpleTaskWithAllFields() {
        List<String> fields = CsvUtil.parseLine(
                "T001,SIMPLE,Ôn tập IO,Đọc lại bài Buổi 21,HIGH,08/12/2026,TODO,java;io,");

        Task task = TaskParser.fromCsv(fields);

        assertInstanceOf(SimpleTask.class, task);
        assertEquals("T001", task.getId());
        assertEquals("Ôn tập IO", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 8), task.getDeadline());
        assertEquals(Status.TODO, task.getStatus());
        assertEquals(List.of("java", "io"), task.getTags());
        assertEquals(0, task.getProgress());
    }

    @Test
    void fromCsv_validChecklistTask_calculatesProgressCorrectly() {
        List<String> fields = CsvUtil.parseLine(
                "T002,CHECKLIST,\"Mini project, phần 1\",Thiết kế,MEDIUM,10/12/2026,IN_PROGRESS,project,[x]Vẽ UML;[ ]Code model");

        Task task = TaskParser.fromCsv(fields);

        assertInstanceOf(ChecklistTask.class, task);
        assertEquals("Mini project, phần 1", task.getTitle());
        assertEquals(50, task.getProgress());
        assertEquals(2, ((ChecklistTask) task).getSteps().size());
    }

    @Test
    void fromCsv_missingColumns_throwsIllegalArgumentException() {
        List<String> fields = CsvUtil.parseLine("T001,SIMPLE,Thiếu cột,HIGH");

        assertThrows(IllegalArgumentException.class, () -> TaskParser.fromCsv(fields));
    }

    @Test
    void fromCsv_invalidDate_throwsDateTimeParseException() {
        List<String> fields = CsvUtil.parseLine(
                "T011,SIMPLE,Ngày sai,Mô tả,HIGH,31/02/2026,TODO,error,");

        assertThrows(DateTimeParseException.class, () -> TaskParser.fromCsv(fields));
    }
}
