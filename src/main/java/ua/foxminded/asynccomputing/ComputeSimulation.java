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

    private final Logger log = LoggerFactory.getLogger(ComputeSimulation.class);

    public ComputeSimulation(int threadCount, int taskCount, int timeOut, int sleepTimeBound) {
        this.threadCount = threadCount;
        this.taskCount = taskCount;
        this.timeOut = timeOut;
        this.sleepTimeBound = sleepTimeBound;
    }

    public void simulateComputation() {
        ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(threadCount);

        long startTime = System.currentTimeMillis();
        List<Future<Long>> futures = new ArrayList<>();
        List<Long> submissionTimes = new ArrayList<>();
        int canceledTasks = 0;
        int completedTasks = 0;

        log.info("Starting {} tasks with {} threads", taskCount, threadCount);

        for (int i = 0; i < taskCount; i++) {
            submissionTimes.add(System.currentTimeMillis());
            Future<Long> future = executor.submit(new ComputationTask(sleepTimeBound, i));
            futures.add(future);
        }

        for (int i = 0; i < futures.size(); i++) {
            Future<Long> future = futures.get(i);

            long elapsedTime = System.currentTimeMillis() - submissionTimes.get(i);
            long remainingTimeout = Math.max(0, (timeOut * 1000L) - elapsedTime);

            try {
                Long result = future.get(remainingTimeout, TimeUnit.MILLISECONDS);
                log.info("Task {} completed with result: {}", i, result);
                completedTasks++;
            } catch (TimeoutException e) {
                log.error("Task {} timed out after {} seconds", i, timeOut);
                future.cancel(true);
                canceledTasks++;
            } catch (ExecutionException e) {
                log.error("Task {} encountered an execution exception: {}", i, e.getCause() != null ? e.getCause().getMessage() : e.getMessage());
                canceledTasks++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Task {} was interrupted", i);
            }
        }

        executor.shutdown();
        long endTime = System.currentTimeMillis();

        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
            log.info("Completed tasks: {}", completedTasks);
            log.info("Canceled tasks: {}", canceledTasks);
            log.info("Time taken: {} ms", (endTime - startTime));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Executor was interrupted");
            executor.shutdownNow();
        }
    }
}
