package ua.foxminded.multithreading;

import org.junit.jupiter.api.RepeatedTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProducerConsumerSimulationTest {

    @RepeatedTest(15)
    void testRunMethodCompletesSuccessfully() {
        ProducerConsumerSimulation simulation = new ProducerConsumerSimulation(
                0, 100, 100, 460, 10, 2
        );
        simulation.run();

        assertEquals(80, simulation.storage.getItemsNumber(), "Storage should contain 80 goods at the end");
    }
}
