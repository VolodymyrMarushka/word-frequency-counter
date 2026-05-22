package javatest.concurrent.queue;

public interface TokenQueue {
    void put(String word) throws InterruptedException;

    String take() throws InterruptedException;
}