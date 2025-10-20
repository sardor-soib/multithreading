package ua.foxminded.asynccomputing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ComputeSimulation {

    private final int threadCount;
    private final int taskCount;
    private final int timeOut;
    private final int sleepTimeBound;
    private final ExecutorService executor;

    private final Logger log = LoggerFactory.getLogger(ComputeSimulation.class);

    public ComputeSimulation(int threadCount, int taskCount, int timeOut, int sleepTimeBound) {
        this(threadCount, taskCount, timeOut, sleepTimeBound, null);
    }

    public ComputeSimulation(int threadCount, int taskCount, int timeOut, int sleepTimeBound, ExecutorService executor) {
        this.threadCount = threadCount;
        this.taskCount = taskCount;
        this.timeOut = timeOut;
        this.sleepTimeBound = sleepTimeBound;
        this.executor = executor != null ? executor : Executors.newFixedThreadPool(threadCount);
    }

    public SimulationResult simulateComputation() {

        long startTime = System.currentTimeMillis();
        int canceledTasks = 0;
        int completedTasks = 0;
        List<CompletableFuture<Long>> futures = new ArrayList<>();

        log.info("Starting {} tasks with {} threads", taskCount, threadCount);

        try {
            for (int i = 0; i < taskCount; i++) {
                CompletableFuture<Long> future = ComputationTask.create(sleepTimeBound, i)
                        .execute(executor).orTimeout(timeOut, TimeUnit.SECONDS);
                futures.add(future);
            }

            for (int i = 0; i < futures.size(); i++) {
                CompletableFuture<Long> future = futures.get(i);
                TaskOutcome outcome = getTaskOutcome(future, i);
                switch (outcome) {
                    case COMPLETED -> completedTasks++;
                    case TIMEOUT, CANCELED -> canceledTasks++;
                }
            }
        } finally {
            shutdownExecutor();
        }

        return new SimulationResult(
                completedTasks,
                canceledTasks,
                System.currentTimeMillis() - startTime);
    }

    TaskOutcome getTaskOutcome(CompletableFuture<Long> future, int taskIndex) {
        try {
            Long result = future.join();
            log.info("Task {} completed with result: {}", taskIndex, result);
            return TaskOutcome.COMPLETED;
        } catch (CompletionException e) {
            if (e.getCause() instanceof TimeoutException) {
                log.error("Task {} timed out after {} seconds", taskIndex, timeOut);
                return TaskOutcome.TIMEOUT;
            } else {
                log.error("Task {} encountered an exception: {}", taskIndex,
                        e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                return TaskOutcome.CANCELED;
            }
        } catch (CancellationException e) {
            log.error("Task {} was cancelled", taskIndex);
            return TaskOutcome.CANCELED;
        }
    }

    private void shutdownExecutor() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(timeOut + 5L, TimeUnit.SECONDS)) {
                log.warn("Forcing shutdown of executor");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while shutting down executor");
            executor.shutdownNow();
        }
    }
}
