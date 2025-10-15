package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Consumer implements Runnable {

    private final Storage storage;
    private final int consumeLimit; // max goods a consumer can consume
    Logger log = LoggerFactory.getLogger(Consumer.class);

    Consumer(Storage storage, int consumeLimit) {
        this.storage = storage;
        this.consumeLimit = consumeLimit;
    }

    @Override
    public void run() {
        log.info("Consumer started in thread {}", Thread.currentThread());
        long startTime = System.currentTimeMillis();
        try {
            for (int i = 0; i < consumeLimit; i++) { // each consumer consumes 460 goods
                storage.getGood();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Consumer was interrupted");
        }
        long endTime = System.currentTimeMillis();
        log.info("Consumer in thread {} consumed {} goods in {} ms", Thread.currentThread(), consumeLimit, (endTime - startTime));
    }
}
