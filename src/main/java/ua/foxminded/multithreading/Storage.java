package ua.foxminded.multithreading;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Storage {

    private final int minValue;
    private final int maxValue;
    private final ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    private final Condition produce = readWriteLock.writeLock().newCondition();
    private final Condition consume = readWriteLock.writeLock().newCondition();
    private int itemsNumber = 0;

    Storage(int minValue, int maxValue) {
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public void addGood() throws InterruptedException {
        readWriteLock.writeLock().lock();
        try {
            while (itemsNumber >= maxValue) {
                produce.await();
            }
            itemsNumber++;
            consume.signalAll();
        } finally {
            readWriteLock.writeLock().unlock();
        }
    }

    public void getGood() throws InterruptedException {
        readWriteLock.writeLock().lock();
        try {
            while (itemsNumber <= minValue) {
                consume.await();
            }
            itemsNumber--;
            produce.signalAll();
        } finally {
            readWriteLock.writeLock().unlock();
        }
    }

    public int getItemsNumber() {
        readWriteLock.readLock().lock();
        try {
            return itemsNumber;
        } finally {
            readWriteLock.readLock().unlock();
        }
    }
}
