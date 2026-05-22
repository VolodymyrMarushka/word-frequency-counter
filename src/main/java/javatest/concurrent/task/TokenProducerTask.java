package javatest.concurrent.task;

import javatest.concurrent.queue.TokenQueue;
import javatest.reader.CharacterReader;
import javatest.tokenizer.WordTokenizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TokenProducerTask implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenProducerTask.class);

    private final TokenQueue queue;
    private final CharacterReader reader;
    private final WordTokenizer tokenizer;

    public TokenProducerTask(TokenQueue queue, CharacterReader reader, WordTokenizer tokenizer) {
        this.queue = queue;
        this.reader = reader;
        this.tokenizer = tokenizer;
    }

    @Override
    public void run() {
        LOGGER.info("Token producer task started.");
        tokenizer.tokenize(reader, word -> {
            try {
                queue.put(word);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        });
        LOGGER.info("Token producer task completed.");

    }

}
