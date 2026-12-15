package com.codegym.taskflow;

import com.codegym.taskflow.repository.CsvTaskRepository;
import com.codegym.taskflow.repository.TaskRepository;
import com.codegym.taskflow.service.TaskService;
import com.codegym.taskflow.view.ConsoleMenu;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    private static final String DATA_PATH = "data/tasks.csv";
    private static final String ERROR_LOG_PATH = "data/error.log";

    public static void main(String[] args) {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
        TaskRepository repository = new CsvTaskRepository(DATA_PATH, ERROR_LOG_PATH);
        TaskService taskService = new TaskService(repository);
        ConsoleMenu menu = new ConsoleMenu(taskService);
        menu.start();
    }
}