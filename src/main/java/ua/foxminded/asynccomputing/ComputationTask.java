package ua.foxminded.asynccomputing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;
import java.util.concurrent.Callable;

public class ComputationTask implements Callable<Long> {

    private final Logger log = LoggerFactory.getLogger(ComputationTask.class);
    private final Random random = new Random();
    private final int sleepTimeBound;
    private final int taskId;

    public ComputationTask(int sleepTimeBound, int taskId) {
        this.sleepTimeBound = sleepTimeBound;
        this.taskId = taskId;
    }

    @Override
    public Long call() throws InterruptedException {

        final long sleepTime = random.nextLong(sleepTimeBound) + 1; // Sleep time between 1 to bound seconds
        log.info("Task {} in thread {} will sleep for {} seconds", taskId, Thread.currentThread().getName(), sleepTime);
        Thread.sleep(sleepTime * 1000L);
        return Thread.currentThread().getId() * 10L;
    }
}




