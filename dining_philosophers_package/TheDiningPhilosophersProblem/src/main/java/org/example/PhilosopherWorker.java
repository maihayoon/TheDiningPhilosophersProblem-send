package org.example;

import java.util.Random;

public class PhilosopherWorker implements Runnable {
    private final PhilosopherState philosopher;
    private final ForkState firstFork;
    private final ForkState secondFork;
    private final Runnable repaintCallback;
    private final Random random = new Random();
    private volatile boolean running = true;
    private Thread thread;

    public PhilosopherWorker(PhilosopherState philosopher, ForkState leftFork, ForkState rightFork, Runnable repaintCallback) {
        this.philosopher = philosopher;
        this.repaintCallback = repaintCallback;

        // Deadlock prevention: every philosopher takes forks by a global order.
        // This removes circular wait, which is one of the required deadlock conditions.
        if (leftFork.getId() < rightFork.getId()) {
            firstFork = leftFork;
            secondFork = rightFork;
        } else {
            firstFork = rightFork;
            secondFork = leftFork;
        }
    }

    public void start() {
        thread = new Thread(this, "Philosopher-" + (philosopher.getId() + 1));
        thread.start();
    }

    public void stopWorker() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
        firstFork.release(philosopher.getId());
        secondFork.release(philosopher.getId());
        philosopher.setStatus(PhilosopherStatus.STOPPED);
        repaintCallback.run();
    }

    public void awaitStop() {
        if (thread == null) {
            return;
        }

        try {
            thread.join(500);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run() {
        while (running) {
            try {
                think();
                takeFork(firstFork, PhilosopherStatus.WAITING_FIRST_FORK);
                sleepRandomUpTo(1000);
                takeFork(secondFork, PhilosopherStatus.WAITING_SECOND_FORK);
                eat();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                running = false;
            } finally {
                firstFork.release(philosopher.getId());
                secondFork.release(philosopher.getId());
                repaintCallback.run();
            }
        }
    }

    private void think() throws InterruptedException {
        philosopher.setStatus(PhilosopherStatus.THINKING);
        repaintCallback.run();
        sleepRandomUpTo(5000);
    }

    private void takeFork(ForkState fork, PhilosopherStatus waitingStatus) throws InterruptedException {
        philosopher.setStatus(waitingStatus);
        repaintCallback.run();

        while (running && !fork.tryTake(philosopher.getId())) {
            Thread.sleep(100);
        }

        repaintCallback.run();
    }

    private void eat() throws InterruptedException {
        philosopher.setStatus(PhilosopherStatus.EATING);
        philosopher.incrementEatCount();
        repaintCallback.run();
        sleepRandomUpTo(1000);
    }

    private void sleepRandomUpTo(int maxMillis) throws InterruptedException {
        Thread.sleep(random.nextInt(maxMillis + 1));
    }
}
