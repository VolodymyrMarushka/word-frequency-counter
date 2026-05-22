package javatest.concurrent.queue;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class InMemoryTokenQueue implements TokenQueue {

    private final BlockingQueue<String> queue;

    public InMemoryTokenQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    @Override
    public void put(String token) throws InterruptedException {
        Objects.requireNonNull(token, "Token must not be null");

        queue.put(token);
    }

    @Override
    public String take() throws InterruptedException {
        return queue.take();
    }

}
