package ua.foxminded.multithreading;

import org.junit.jupiter.api.RepeatedTest;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

class ProducerConsumerSimulationTest {

    @RepeatedTest(15)
    void testProducersConsumersLeave80Goods() throws InterruptedException {
        Storage storage = new Storage();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            threads.add(new Thread(new Producer(storage)));
        }
        for (int i = 0; i < 2; i++) {
            threads.add(new Thread(new Consumer(storage)));
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        assertEquals(80, storage.getItemsNumber(), "Storage should contain 80 goods at the end");
    }
}
