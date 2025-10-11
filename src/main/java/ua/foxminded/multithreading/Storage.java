package ua.foxminded.multithreading;

public class Storage {

    private static final int minValue = 0;
    private static final int maxValue = 100;

    private int itemsNumber = 0;

    public synchronized void addGood() throws InterruptedException {
        if (itemsNumber == maxValue) {
            wait();
        }
        itemsNumber++;
        notifyAll();
    }

    public synchronized void getGood() throws InterruptedException {
        if (itemsNumber == minValue) {
            wait();
        }
        itemsNumber--;
        notifyAll();
    }

    public synchronized int getItemsNumber() {
        return itemsNumber;
    }
}
