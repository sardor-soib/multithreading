package ua.foxminded.multithreading;

public class Storage {

    private final int minValue;
    private final int maxValue;
    private int itemsNumber = 0;

    Storage(int minValue, int maxValue) {
        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public synchronized void addGood() throws InterruptedException {
        if (itemsNumber >= maxValue) {
            wait();
        }
        itemsNumber++;
        notifyAll();
    }

    public synchronized void getGood() throws InterruptedException {
        if (itemsNumber <= minValue) {
            wait();
        }
        itemsNumber--;
        notifyAll();
    }

    public synchronized int getItemsNumber() {
        return itemsNumber;
    }
}
