package ua.foxminded.multithreading;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ProducerConsumerSimulation {

    private static final Logger log = LoggerFactory.getLogger(ProducerConsumerSimulation.class);

    private final int storageMinValue;
    private final int storageMaxValue;
    private final int produceLimit;
    private final int consumeLimit;
    private final int producerCount;
    private final int consumerCount;

    private final int coreCount = Runtime.getRuntime().availableProcessors();

    Storage storage;

    public ProducerConsumerSimulation(
            int storageMinValue, int storageMaxValue,
            int produceLimit, int consumeLimit,
            int producerCount, int consumerCount) {
        this.storageMinValue = storageMinValue;
        this.storageMaxValue = storageMaxValue;
        this.produceLimit = produceLimit;
        this.consumeLimit = consumeLimit;
        this.producerCount = producerCount;
        this.consumerCount = consumerCount;
    }

    public void run() {

        storage = new Storage(storageMinValue, storageMaxValue);
        int queueCapacity = Math.max(1, (producerCount + consumerCount) - coreCount);


        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                Math.max(1, Math.round((float) coreCount / 4)),
                coreCount,
                60L, //default is 60 seconds
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(queueCapacity)
        );
        executor.allowCoreThreadTimeOut(true);

        log.info("Initial thread pool size: {}", executor.getCorePoolSize());
        log.info("Maximum thread pool size: {}", executor.getMaximumPoolSize());

        log.info("Goods in storage: {}", storage.getItemsNumber());
        final Long startTime = System.currentTimeMillis();

        for (int i = 0; i < consumerCount; i++) {
            executor.execute(new Consumer(storage, consumeLimit));
        }

        for (int i = 0; i < producerCount; i++) {
            executor.execute(new Producer(storage, produceLimit));
        }

        executor.shutdown();
        try {
            if (executor.awaitTermination(1, TimeUnit.HOURS)) {
                final Long endTime = System.currentTimeMillis();
                log.info("Goods in storage after producing and consuming: {}", storage.getItemsNumber());
                log.info("Time taken: {} ms", (endTime - startTime));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Executor was interrupted");
        } finally {
            executor.shutdownNow();
            log.info("Executor was shut down");
        }
    }
}
