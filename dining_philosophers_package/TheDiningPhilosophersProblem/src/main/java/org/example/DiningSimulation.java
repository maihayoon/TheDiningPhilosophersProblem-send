package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DiningSimulation {
    public static final int MIN_PHILOSOPHERS = 2;
    public static final int INITIAL_PHILOSOPHERS = 5;
    public static final int MAX_PHILOSOPHERS = 7;

    private final List<PhilosopherState> philosophers = new ArrayList<>();
    private final List<ForkState> forks = new ArrayList<>();
    private final List<PhilosopherWorker> workers = new ArrayList<>();
    private Runnable repaintCallback = () -> {
    };

    public DiningSimulation() {
        rebuild(INITIAL_PHILOSOPHERS, List.of());
    }

    public synchronized void setRepaintCallback(Runnable repaintCallback) {
        this.repaintCallback = repaintCallback;
    }

    public synchronized void start() {
        workers.forEach(PhilosopherWorker::start);
    }

    public synchronized void addPhilosopher() {
        if (philosophers.size() >= MAX_PHILOSOPHERS) {
            return;
        }

        rebuild(philosophers.size() + 1, philosophers);
        start();
    }

    public synchronized void stopPhilosophers(List<Integer> idsToRemove) {
        if (idsToRemove.isEmpty() || philosophers.size() <= MIN_PHILOSOPHERS) {
            return;
        }

        Set<Integer> selected = new HashSet<>(idsToRemove);
        List<PhilosopherState> remaining = new ArrayList<>();

        for (int i = 0; i < philosophers.size(); i++) {
            if (!selected.contains(i) || remaining.size() < MIN_PHILOSOPHERS && philosophers.size() - selected.size() < MIN_PHILOSOPHERS) {
                remaining.add(philosophers.get(i));
            }
        }

        if (remaining.size() < MIN_PHILOSOPHERS) {
            remaining = philosophers.stream()
                    .limit(MIN_PHILOSOPHERS)
                    .toList();
        }

        rebuild(remaining.size(), remaining);
        start();
    }

    public synchronized int getPhilosopherCount() {
        return philosophers.size();
    }

    public synchronized List<PhilosopherState> getPhilosophersSnapshot() {
        return List.copyOf(philosophers);
    }

    public synchronized List<ForkState> getForksSnapshot() {
        return List.copyOf(forks);
    }

    private void rebuild(int count, List<PhilosopherState> previousStates) {
        stopAllWorkers();

        philosophers.clear();
        forks.clear();
        workers.clear();

        List<PhilosopherState> sortedPrevious = previousStates.stream()
                .sorted(Comparator.comparingInt(PhilosopherState::getId))
                .toList();

        for (int i = 0; i < count; i++) {
            PhilosopherState state = new PhilosopherState(i);
            if (i < sortedPrevious.size()) {
                state.setEatCount(sortedPrevious.get(i).getEatCount());
            }
            philosophers.add(state);
        }

        for (int i = 0; i < count; i++) {
            forks.add(new ForkState(i));
        }

        for (int i = 0; i < count; i++) {
            PhilosopherState philosopher = philosophers.get(i);
            ForkState leftFork = forks.get((i + count - 1) % count);
            ForkState rightFork = forks.get(i);
            workers.add(new PhilosopherWorker(philosopher, leftFork, rightFork, repaintCallback));
        }

        repaintCallback.run();
    }

    private void stopAllWorkers() {
        workers.forEach(PhilosopherWorker::stopWorker);
        workers.forEach(PhilosopherWorker::awaitStop);
        forks.forEach(ForkState::forceRelease);
    }
}
