package com.codegym.taskflow.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChecklistTask extends Task {
    private List<String> steps;

    public ChecklistTask(String id, String title, String description, Priority priority, LocalDate deadline,
            Status status, List<String> tags, List<String> steps) {
        super(id, title, description, priority, deadline, status, tags);
        this.steps = (steps == null) ? new ArrayList<>() : new ArrayList<>(steps);
    }

    public List<String> getSteps() {
        return new ArrayList<>(steps);
    }

    @Override
    public int getProgress() {
        if (steps.isEmpty()) {
            return 0;
        }
        int done = 0;
        for (String step : steps) {
            if (step != null && step.startsWith("[x]")) {
                done++;
            }
        }
        return (done * 100) / steps.size();
    }

    @Override
    public String getType() {

        return "CHECKLIST";
    }

    @Override
    protected String stepsToCsv() {
        return String.join(";", steps);
    }
}
