package ua.foxminded.asynccomputing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    public static void main(String[] args) {

        Logger log = LoggerFactory.getLogger(Main.class);

        SimulationResult result = new ComputeSimulation(
                4,
                5,
                3,
                6
        ).simulateComputation();

        log.info("Simulation completed: {} tasks succeeded, {} tasks canceled in {} ms",
                result.completedTasks(),
                result.canceledTasks(),
                result.totalTimeMillis()
        );

    }
}
