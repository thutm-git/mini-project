package com.codegym.taskflow.util;

import com.codegym.taskflow.model.ChecklistTask;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class TaskParser {
    private static final int COLUMN_COUNT = 9;

    private TaskParser() {
    }

    public static Task fromCsv(List<String> fields) {
        if (fields == null || fields.size() != COLUMN_COUNT) {
            throw new IllegalArgumentException("Số cột không hợp lệ (cần " + COLUMN_COUNT + " cột)");
        }

        String id = fields.get(0).trim();
        String type = fields.get(1).trim().toUpperCase();
        String title = fields.get(2).trim();
        String description = fields.get(3).trim();

        if (id.isEmpty() || title.isEmpty()) {
            throw new IllegalArgumentException("Mã công việc hoặc tiêu đề không được rỗng");
        }

        Priority priority = Priority.valueOf(fields.get(4).trim().toUpperCase());
        LocalDate deadline = DateUtil.parse(fields.get(5).trim());
        Status status = Status.valueOf(fields.get(6).trim().toUpperCase());
        List<String> tags = splitBySemicolon(fields.get(7));

        if ("SIMPLE".equals(type)) {
            return new SimpleTask(id, title, description, priority, deadline, status, tags);
        }
        if ("CHECKLIST".equals(type)) {
            List<String> steps = splitBySemicolon(fields.get(8));
            return new ChecklistTask(id, title, description, priority, deadline, status, tags, steps);
        }
        throw new IllegalArgumentException("Loại công việc không hợp lệ: " + type);
    }

    private static List<String> splitBySemicolon(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return result;
        }
        for (String part : raw.split(";")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
