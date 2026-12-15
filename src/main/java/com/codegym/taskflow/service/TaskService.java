package com.codegym.taskflow.service;

import com.codegym.taskflow.exception.TaskNotFoundException;
import com.codegym.taskflow.model.ChecklistTask;
import com.codegym.taskflow.model.Priority;
import com.codegym.taskflow.model.SimpleTask;
import com.codegym.taskflow.model.Status;
import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.repository.TaskRepository;
import com.codegym.taskflow.util.SearchUtil;
import com.codegym.taskflow.util.SortUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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

    public Task searchById(String id) {
        List<Task> sorted = new ArrayList<>(tasks);
        SortUtil.insertionSort(sorted, Comparator.comparing(Task::getId, String.CASE_INSENSITIVE_ORDER));
        int index = SearchUtil.binarySearchById(sorted, id);
        if (index < 0) {
            throw new TaskNotFoundException("Không tìm thấy công việc mã: " + id);
        }
        return sorted.get(index);
    }

    public List<Task> searchByTitle(String keyword) {
        return SearchUtil.linearSearchByTitle(tasks, keyword);
    }

    public void sortTasks(Comparator<Task> comparator, boolean useBubbleSort) {
        if (comparator == null) {
            throw new IllegalArgumentException("Tiêu chí sắp xếp không được để trống.");
        }
        if (useBubbleSort) {
            SortUtil.bubbleSort(tasks, comparator);
        } else {
            SortUtil.insertionSort(tasks, comparator);
        }
    }

    public Map<Status, Integer> getStatistics() {
        Map<Status, Integer> stats = new HashMap<>();
        for (Status status : Status.values()) {
            stats.put(status, 0);
        }
        for (Task task : tasks) {
            stats.put(task.getStatus(), stats.get(task.getStatus()) + 1);
        }
        return stats;
    }

    public Map<Priority, Integer> getStatisticsByPriority() {
        Map<Priority, Integer> stats = new HashMap<>();
        for (Priority priority : Priority.values()) {
            stats.put(priority, 0);
        }
        for (Task task : tasks) {
            stats.put(task.getPriority(), stats.get(task.getPriority()) + 1);
        }
        return stats;
    }

    public List<Task> getOverdueTasks() {
        LocalDate today = LocalDate.now();
        List<Task> overdue = new ArrayList<>();
        for (Task task : tasks) {
            if (task.getStatus() != Status.DONE && task.getDeadline().isBefore(today)) {
                overdue.add(task);
            }
        }
        return overdue;
    }

    public Map<String, List<Task>> groupByTag() {
        Map<String, List<Task>> grouped = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Task task : tasks) {
            for (String tag : task.getTags()) {
                grouped.computeIfAbsent(tag, k -> new ArrayList<>()).add(task);
            }
        }
        return grouped;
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