package ua.foxminded.multithreading;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Storage {

    private final int minValue;
    private final int maxValue;
    private final Lock lock = new ReentrantLock();
    private final Condition produce = lock.newCondition();
    private final Condition consume = lock.newCondition();
    private int itemsNumber = 0;

    Storage(int minValue, int maxValue) {
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public void addGood() throws InterruptedException {
        lock.lock();

        try {
            while (itemsNumber >= maxValue) {
                produce.await();
            }
            itemsNumber++;
            consume.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public void getGood() throws InterruptedException {
        lock.lock();
        try {
            while (itemsNumber <= minValue) {
                consume.await();
            }
            itemsNumber--;
            produce.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public int getItemsNumber() {
        lock.lock();
        try {
            return itemsNumber;
        } finally {
            lock.unlock();
        }
    }
}
