package org.example;

public class PhilosopherState {
    private final int id;
    private volatile PhilosopherStatus status = PhilosopherStatus.THINKING;
    private volatile int eatCount;

    public PhilosopherState(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public PhilosopherStatus getStatus() {
        return status;
    }

    public void setStatus(PhilosopherStatus status) {
        this.status = status;
    }

    public int getEatCount() {
        return eatCount;
    }

    public void incrementEatCount() {
        eatCount++;
    }

    public void setEatCount(int eatCount) {
        this.eatCount = eatCount;
    }
}
