package javatest.concurrent.task;

import javatest.concurrent.queue.PoisonPill;
import javatest.concurrent.queue.TokenQueue;
import javatest.counter.WordCounter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TokenConsumerTask implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenConsumerTask.class);

    private final TokenQueue queue;
    private final WordCounter counter;

    public TokenConsumerTask(TokenQueue queue,
                             WordCounter counter) {
        this.queue = queue;
        this.counter = counter;
    }

    @Override
    public void run() {
        LOGGER.info("Token consumer task started.");

        try {
            while (true) {
                String word = queue.take();

                if (PoisonPill.VALUE.equals(word)) {
                    LOGGER.info("Token consumer received poison pill. Shutting down.");
                    break;
                }

                counter.add(word);
            }

            LOGGER.info("Token consumer task completed.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.info("Token consumer task interrupted");
        }
        LOGGER.info("Count consumer task completed.");
    }
}
