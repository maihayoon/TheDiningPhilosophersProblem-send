package org.example;

public enum PhilosopherStatus {
    THINKING("Thinking"),
    WAITING_FIRST_FORK("Waiting for first fork"),
    WAITING_SECOND_FORK("Waiting for second fork"),
    EATING("Eating"),
    STOPPED("Stopped");

    private final String label;

    PhilosopherStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
