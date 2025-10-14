package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Producer implements Runnable {

    private final Logger log = LoggerFactory.getLogger(Producer.class);

    private final Storage storage;
    private final int produceLimit; // max goods a producer can produce

    Producer(Storage storage, int produceLimit) {
        this.storage = storage;
        this.produceLimit = produceLimit;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < produceLimit; i++) {
                storage.addGood();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Producer was interrupted");
        }
    }
}
