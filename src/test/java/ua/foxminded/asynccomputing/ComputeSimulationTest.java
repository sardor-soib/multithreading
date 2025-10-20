package ua.foxminded.asynccomputing;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class ComputeSimulationTest {

    @Test
    void testFutureReturnsCorrectResult() throws ExecutionException, InterruptedException {
        CompletableFuture<Long> future = CompletableFuture.completedFuture(42L);

        Long result = future.get();

        assertEquals(42L, result);
        assertTrue(future.isDone());
    }

    @Test
    void testFutureGetWithTimeoutThrowsTimeoutException() {
        CompletableFuture<Long> future = new CompletableFuture<>();
        CompletableFuture<Long> timeoutFuture = future.orTimeout(1, TimeUnit.SECONDS);

        ExecutionException exception = assertThrows(ExecutionException.class,
                () -> timeoutFuture.get(2, TimeUnit.SECONDS));

        assertInstanceOf(TimeoutException.class, exception.getCause());
    }

    @Test
    void testGetTaskOutcomeReturnsCompletedForSuccessfulTask() {
        CompletableFuture<Long> future = CompletableFuture.completedFuture(100L);
        ComputeSimulation simulation = new ComputeSimulation(4, 5, 3, 6);

        TaskOutcome outcome = simulation.getTaskOutcome(future, 0);

        assertEquals(TaskOutcome.COMPLETED, outcome);
    }

    @Test
    void testGetTaskOutcomeReturnsTimeoutForTimedOutTask() {
        CompletableFuture<Long> future = new CompletableFuture<>();
        future.completeExceptionally(new CompletionException(new TimeoutException()));
        ComputeSimulation simulation = new ComputeSimulation(4, 5, 3, 6);

        TaskOutcome outcome = simulation.getTaskOutcome(future, 0);

        assertEquals(TaskOutcome.TIMEOUT, outcome);
    }

    @Test
    void testGetTaskOutcomeReturnsCanceledForCancelledTask() {
        CompletableFuture<Long> future = new CompletableFuture<>();
        future.cancel(true);
        ComputeSimulation simulation = new ComputeSimulation(4, 5, 3, 6);

        TaskOutcome outcome = simulation.getTaskOutcome(future, 0);

        assertEquals(TaskOutcome.CANCELED, outcome);
    }

    @Test
    void testSimulateComputationReturnsSimulationResult() {
        ComputeSimulation simulation = new ComputeSimulation(4, 5, 3, 6);

        SimulationResult result = simulation.simulateComputation();

        assertNotNull(result);
        assertInstanceOf(SimulationResult.class, result);
    }
}
