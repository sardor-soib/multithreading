package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Consumer implements Runnable {

    private final Storage storage;
    private final int consumeLimit; // max goods a consumer can consume
    Logger logger = LoggerFactory.getLogger(Consumer.class);

    Consumer(Storage storage, int consumeLimit) {
        this.storage = storage;
        this.consumeLimit = consumeLimit;
    }

    @Override
    public void run() {

        try {
            for (int i = 0; i < consumeLimit; i++) { // each consumer consumes 460 goods
                storage.getGood();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Consumer was interrupted");
        }
    }
}
