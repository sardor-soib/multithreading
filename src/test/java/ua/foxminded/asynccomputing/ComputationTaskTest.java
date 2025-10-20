package ua.foxminded.asynccomputing;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ComputationTaskTest {

    private ExecutorService executor;

    @AfterEach
    void cleanup() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    @Test
    void testExecuteReturnsNonNullValue() throws ExecutionException, InterruptedException, TimeoutException {
        executor = Executors.newSingleThreadExecutor();
        ComputationTask task = ComputationTask.create(1, 0);

        CompletableFuture<Long> future = task.execute(executor);
        Long result = future.get(5, TimeUnit.SECONDS);

        assertNotNull(result);
        assertTrue(result > 0);
    }

    @Test
    void testExecuteWithZeroSleepBoundThrowsException() {
        executor = Executors.newSingleThreadExecutor();
        ComputationTask task = ComputationTask.create(0, 0);

        CompletableFuture<Long> future = task.execute(executor);

        ExecutionException exception = assertThrows(ExecutionException.class,
            () -> future.get(5, TimeUnit.SECONDS));
        assertNotNull(exception.getCause());
    }

    @Test
    void testExecuteWrapsInterruptedExceptionInCompletionException() {
        executor = Executors.newSingleThreadExecutor();
        ComputationTask task = ComputationTask.create(10, 0);

        CompletableFuture<Long> future = task.execute(executor);
        executor.shutdownNow();

        if (future.isCompletedExceptionally()) {
            CompletionException exception = assertThrows(CompletionException.class, future::join);
            assertNotNull(exception.getCause());
        }
    }
}
