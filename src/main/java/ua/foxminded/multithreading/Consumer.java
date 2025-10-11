package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Consumer implements Runnable {

    Logger logger = LoggerFactory.getLogger(Consumer.class);

    private final Storage storage;

    Consumer (Storage storage) {
        this.storage = storage;
    }

    @Override
    public void run() {

        try {
            for (int i = 0; i < 460; i++) { // each consumer consumes 460 goods
                storage.getGood();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Consumer was interrupted");
        }
    }
}
