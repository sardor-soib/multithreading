package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class ProducerConsumerSimulation {

    private static final Logger log = LoggerFactory.getLogger(ProducerConsumerSimulation.class);

    public static void run(){

        Storage storage = new Storage();

        List<Thread> threads = new ArrayList<>();

        log.info("Goods in storage: {}", storage.getItemsNumber());
        final Long startTime = System.currentTimeMillis();

        for (int i = 0; i < 10; i++) {
            Thread thread = new Thread(new Producer(storage), "Producer-" + i);
            threads.add(thread);
        }

        for (int i = 0; i < 2; i++) {
            Thread thread = new Thread(new Consumer(storage), "Consumer-" + i);
            threads.add(thread);
        }

        for (Thread thread : threads){
            thread.start();
            log.info("{} started", thread.getName());
        }


        try {
            for (Thread thread : threads) thread.join();
        } catch (InterruptedException e){
            log.error("Main thread was interrupted");
        }

        final Long endTime = System.currentTimeMillis();
        log.info("Goods in storage after producing and consuming: {}", storage.getItemsNumber());
        log.info("Time taken: {} ms", (endTime - startTime));
    }
}
