package ua.foxminded.multithreading;

public class Main {

    public static void main(String[] args) {
        new ProducerConsumerSimulation(10, 2).run();
    }
}
