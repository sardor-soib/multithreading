package ua.foxminded.multithreading;

public class Main {

    public static void main(String[] args) {
        new ProducerConsumerSimulation(
                0,
                100,
                100,
                460,
                10,
                2
        ).run();
    }
}
