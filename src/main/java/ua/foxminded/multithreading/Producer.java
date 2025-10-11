package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Producer implements Runnable {

    private final Storage storage;
    private final Logger log = LoggerFactory.getLogger(Producer.class);

    Producer(Storage storage) {
        this.storage = storage;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 100; i++) { // each producer produces 100 goods
                storage.addGood();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Producer was interrupted");
        }
    }
}
