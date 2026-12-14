package com.codegym.taskflow;

import com.codegym.taskflow.model.Task;
import com.codegym.taskflow.repository.CsvTaskRepository;
import com.codegym.taskflow.repository.TaskRepository;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        TaskRepository repo = new CsvTaskRepository("data/tasks.csv", "data/error.log");
        List<Task> tasks = repo.findAll();
        System.out.println("Đã nạp " + tasks.size() + " công việc hợp lệ:");
        for (Task t : tasks) {
            System.out.println(" - " + t);
        }
    }
}