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
        log.info("Producer started in thread {}", Thread.currentThread());
        long startTime = System.currentTimeMillis();
        try {

            for (int i = 0; i < produceLimit; i++) {
                storage.addGood();
            }
            log.info("Producer finished producing {} goods in thread {}", produceLimit, Thread.currentThread());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Producer was interrupted");
        }
        long endTime = System.currentTimeMillis();
        log.info("Producer in thread {} produced {} goods in {} ms", Thread.currentThread(), produceLimit, (endTime - startTime));
    }
}
