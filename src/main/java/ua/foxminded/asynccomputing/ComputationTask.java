package ua.foxminded.asynccomputing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;

public class ComputationTask {

    private final Logger log = LoggerFactory.getLogger(ComputationTask.class);
    private final Random random = new Random();
    private final int sleepTimeBound;
    private final int taskId;

    ComputationTask(int sleepTimeBound, int taskId) {
        this.sleepTimeBound = sleepTimeBound;
        this.taskId = taskId;
    }

    public static ComputationTask create(int sleepTimeBound, int taskId) {
        return new ComputationTask(sleepTimeBound, taskId);
    }

    public CompletableFuture<Long> execute(ExecutorService executor) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                final long sleepTime = random.nextLong(sleepTimeBound) + 1; // Sleep time between 1 to bound seconds
                log.info("Task {} will sleep for {} seconds", taskId, sleepTime);
                Thread.sleep(sleepTime * 1000L);
                return Thread.currentThread().getId() * 10L;
            } catch (InterruptedException e) {
                log.error("Task {} was interrupted", taskId);
                Thread.currentThread().interrupt();
                throw new CompletionException("Task interrupted", e);
            }
        }, executor);
    }
}




