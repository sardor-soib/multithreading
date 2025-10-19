package ua.foxminded.asynccomputing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ComputeSimulationTest {

    private static final int THREAD_COUNT = 4;
    private static final int TASK_COUNT = 5;
    private static final int TIMEOUT_SECONDS = 3;
    private static final int SLEEP_TIME_BOUND = 6;

    @Test
    void testFutureReturnsCorrectResult() throws ExecutionException, InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        // use a small bound so the task is likely to finish quickly
        ComputationTask task = new ComputationTask(1, 0);

        Future<Long> future = executor.submit(task);
        Long result = future.get();

        assertNotNull(result);
        assertTrue(future.isDone());

        executor.shutdownNow();
    }

    @Test
    void testFutureGetWithTimeoutThrowsTimeoutException() {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        BlockingCallable blocking = new BlockingCallable();

        Future<Long> future = executor.submit(blocking);

        assertThrows(TimeoutException.class, () -> future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));

        future.cancel(true);
        executor.shutdownNow();
    }

    @Test
    void testFutureGetWithSufficientTimeoutCompletes() throws ExecutionException, InterruptedException, TimeoutException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        ComputationTask task = new ComputationTask(2, 0);

        Future<Long> future = executor.submit(task);
        Long result = future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

        assertNotNull(result);

        executor.shutdownNow();
    }

    @Test
    @Timeout(15)
    void testSimulationCompletesAllTasksWithinTimeout() {
        // Use small sleep bound so tasks are likely to finish within timeout
        ComputeSimulation simulation = new ComputeSimulation(THREAD_COUNT, TASK_COUNT, TIMEOUT_SECONDS, 1);

        assertDoesNotThrow(simulation::simulateComputation);
    }

    @Test
    @Timeout(15)
    void testSimulationHandlesTaskTimeouts() {
        // Configure a short overall timeout and larger sleep bound to force some timeouts
        ComputeSimulation simulation = new ComputeSimulation(THREAD_COUNT, TASK_COUNT, 1, SLEEP_TIME_BOUND);

        // Simulation should finish (it cancels timed-out tasks internally)
        assertDoesNotThrow(simulation::simulateComputation);
    }

    @Test
    void testFutureCancellationAfterTimeout() {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        BlockingCallable blocking = new BlockingCallable();

        Future<Long> future = executor.submit(blocking);

        assertThrows(TimeoutException.class, () -> future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));

        boolean cancelled = future.cancel(true);

        assertTrue(cancelled || future.isDone());
        assertTrue(future.isCancelled() || future.isDone());

        executor.shutdownNow();
    }

    @Test
    void testMultipleFuturesWithMixedCompletionTimes() {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        Future<Long> fastTask = executor.submit(() -> 150L);
        Future<Long> slowTask = executor.submit(new BlockingCallable());

        assertDoesNotThrow(() -> {
            Long result = fastTask.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            assertNotNull(result);
        });

        assertThrows(TimeoutException.class, () -> slowTask.get(TIMEOUT_SECONDS, TimeUnit.SECONDS));

        slowTask.cancel(true);
        executor.shutdownNow();
    }

    @Test
    void testComputationTaskReturnsValueNotNull() throws ExecutionException, InterruptedException {
        ComputationTask task = new ComputationTask(1, 3);
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);

        Future<Long> future = executor.submit(task);
        Long result = future.get();

        assertNotNull(result);

        executor.shutdownNow();
    }

    @Test
    @Timeout(15)
    void testSimulationWithMainParameters() {
        ComputeSimulation simulation = new ComputeSimulation(THREAD_COUNT, TASK_COUNT, TIMEOUT_SECONDS, SLEEP_TIME_BOUND);

        assertDoesNotThrow(simulation::simulateComputation);
    }

    @Test
    @Timeout(10)
    void testAllTasksCompleteWhenUnderTimeout() {
        // All tasks likely finish because bound is <= timeout
        ComputeSimulation simulation = new ComputeSimulation(THREAD_COUNT, TASK_COUNT, TIMEOUT_SECONDS, 2);

        assertDoesNotThrow(simulation::simulateComputation);
    }

    // Blocking callable used to simulate long-running tasks in tests
    static class BlockingCallable implements Callable<Long> {
        @Override
        public Long call() throws InterruptedException {
            try {
                // Wait forever until interrupted
                new CountDownLatch(1).await();
                return 999L;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw e;
            }
        }
    }
}
