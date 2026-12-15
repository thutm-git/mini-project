package com.codegym.taskflow.service;

import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.ChecklistTask;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.repository.TaskRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskService {
    private final TaskRepository repository;
    private final List<Task> tasks;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
        this.tasks = new ArrayList<>(repository.findAll());
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Task> getTasksByStatus(Status status) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }
        return result;
    }

    public Task findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new TaskNotFoundException("Không tìm thấy công việc mã: " + id);
        }
        for (Task task : tasks) {
            if (task.getId().equalsIgnoreCase(id.trim())) {
                return task;
            }
        }
        throw new TaskNotFoundException("Không tìm thấy công việc mã: " + id);
    }

    public Task addSimpleTask(String title, String description, Priority priority,
            LocalDate deadline, List<String> tags) {
        validateTitleAndDeadline(title, deadline);
        validatePriority(priority);
        String cleanDesc = (description == null) ? "" : description.trim();
        Task task = new SimpleTask(Task.generateId(), title.trim(), cleanDesc,
                priority, deadline, Status.TODO, tags);
        tasks.add(task);
        repository.saveAll(tasks);
        return task;
    }

    public Task addChecklistTask(String title, String description, Priority priority,
            LocalDate deadline, List<String> tags, List<String> steps) {
        validateTitleAndDeadline(title, deadline);
        validatePriority(priority);
        String cleanDesc = (description == null) ? "" : description.trim();
        Task task = new ChecklistTask(Task.generateId(), title.trim(), cleanDesc,
                priority, deadline, Status.TODO, tags, steps);
        tasks.add(task);
        repository.saveAll(tasks);
        return task;
    }

    public void updateTask(String id, String newTitle, String newDescription,
            Priority newPriority, LocalDate newDeadline) {
        Task task = findById(id);
        if (newDeadline != null && newDeadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Hạn chót không được nằm trong quá khứ.");
        }
        if (newTitle != null && !newTitle.trim().isEmpty()) {
            task.setTitle(newTitle.trim());
        }
        if (newDescription != null && !newDescription.trim().isEmpty()) {
            task.setDescription(newDescription.trim());
        }
        if (newPriority != null) {
            task.setPriority(newPriority);
        }
        if (newDeadline != null) {
            task.setDeadline(newDeadline);
        }
        repository.saveAll(tasks);
    }

    public void changeStatus(String id) {
        Task task = findById(id);
        task.moveToNextStatus();
        repository.saveAll(tasks);
    }

    public void deleteTask(String id) {
        Task task = findById(id);
        tasks.remove(task);
        repository.saveAll(tasks);
    }

    private void validatePriority(Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Mức ưu tiên không được để trống.");
        }
    }

    private void validateTitleAndDeadline(String title, LocalDate deadline) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Tiêu đề không được để trống.");
        }
        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Hạn chót không hợp lệ hoặc nằm trong quá khứ.");
        }
    }
}