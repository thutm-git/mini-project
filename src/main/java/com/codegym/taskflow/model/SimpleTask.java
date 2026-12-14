package com.codegym.taskflow.model;

import java.time.LocalDate;
import java.util.List;

public class SimpleTask extends Task {
    public SimpleTask(String id, String title, String description, Priority priority,
            LocalDate deadline, Status status, List<String> tags) {
        super(id, title, description, priority, deadline, status, tags);
    }

    @Override
    public String getType() {
        return "SIMPLE";
    }

    @Override
    public int getProgress() {
        if (getStatus() == Status.DONE) {
            return 100;
        }
        return 0;
    }

    @Override
    protected String stepsToCsv() {
        return "";
    }
}
