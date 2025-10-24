package ua.foxminded.asynccomputing;

public record SimulationResult(int completedTasks, int canceledTasks, long totalTimeMillis) {
}
