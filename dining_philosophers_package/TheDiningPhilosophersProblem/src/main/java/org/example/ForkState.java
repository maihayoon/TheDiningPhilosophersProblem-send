package org.example;

public class ForkState {
    private final int id;
    private boolean held;
    private int holderId = -1;

    public ForkState(int id) {
        this.id = id;
    }

    public synchronized boolean tryTake(int philosopherId) {
        if (held) {
            return false;
        }

        held = true;
        holderId = philosopherId;
        return true;
    }

    public synchronized void release(int philosopherId) {
        if (held && holderId == philosopherId) {
            held = false;
            holderId = -1;
        }
    }

    public synchronized void forceRelease() {
        held = false;
        holderId = -1;
    }

    public int getId() {
        return id;
    }

    public synchronized boolean isHeld() {
        return held;
    }

    public synchronized int getHolderId() {
        return holderId;
    }
}
