package ua.foxminded.multithreading;

import org.junit.jupiter.api.RepeatedTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProducerConsumerSimulationTest {

    @RepeatedTest(15)
    void testProducersConsumersLeave80Goods() throws InterruptedException {

        Storage storage = new Storage(0, 100);
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            threads.add(new Thread(new Producer(storage, 100)));
        }
        for (int i = 0; i < 2; i++) {
            threads.add(new Thread(new Consumer(storage, 460)));
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        assertEquals(80, storage.getItemsNumber(), "Storage should contain 80 goods at the end");
    }
}
