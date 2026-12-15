package com.codegym.taskflow.repository;

import com.codegym.taskflow.exception.DataAccessException;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.util.CsvUtil;
import com.codegym.taskflow.util.TaskParser;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CsvTaskRepository implements TaskRepository {
    private static final String HEADER = "id,type,title,description,priority,deadline,status,tags,steps";

    private final File dataFile;
    private final File errorLogFile;

    public CsvTaskRepository(String dataPath, String errorLogPath) {
        this.dataFile = new File(dataPath);
        this.errorLogFile = new File(errorLogPath);
    }

    @Override
    public void saveAll(List<Task> tasks) {
        writeFile(tasks);
    }

    private void writeFile(List<Task> tasks) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Task task : tasks) {
            lines.add(task.toCsv());
        }

        ensureParentDir(dataFile);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dataFile), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể ghi file dữ liệu: " + dataFile.getPath(), e);
        }
    }

    private void appendErrors(List<String> errors) {
        ensureParentDir(errorLogFile);
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(errorLogFile, true), StandardCharsets.UTF_8))) {
            for (String error : errors) {
                writer.write(error);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể ghi file log lỗi: " + errorLogFile.getPath(), e);
        }
    }

    private void ensureParentDir(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    @Override
    public List<Task> findAll() {
        if (!dataFile.exists()) {
            writeFile(new ArrayList<>());
            return new ArrayList<>();
        }

        List<Task> tasks = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
            reader.readLine(); // bỏ dòng tiêu đề (dòng 1)
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                parseSingleLine(line, lineNumber, seenIds, tasks, errors);
            }
        } catch (IOException e) {
            throw new DataAccessException("Không thể đọc file dữ liệu: " + dataFile.getPath(), e);
        }

        if (!errors.isEmpty()) {
            appendErrors(errors);
        }
        return tasks;
    }

    private void parseSingleLine(String line, int lineNumber, Set<String> seenIds,
            List<Task> tasks, List<String> errors) {
        try {
            Task task = TaskParser.fromCsv(CsvUtil.parseLine(line));
            if (!seenIds.add(task.getId().toUpperCase())) {
                throw new IllegalArgumentException("Trùng mã công việc: " + task.getId());
            }
            tasks.add(task);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            errors.add("Dòng " + lineNumber + ": " + e.getMessage());
        }
    }
}
