package javatest.app;

import javatest.counter.WordCounter;
import javatest.reader.CharacterReader;
import javatest.report.Reporter;
import javatest.sorter.WordFrequencySorter;
import javatest.tokenizer.WordTokenizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SimpleWordFrequencyApp {

    private static final Logger LOGGER = LoggerFactory.getLogger(SimpleWordFrequencyApp.class);

    private final CharacterReader reader;
    private final WordTokenizer tokenizer;
    private final WordCounter counter;
    private final WordFrequencySorter sorter;
    private final Reporter reporter;

    public SimpleWordFrequencyApp(CharacterReader reader,
                                  WordTokenizer tokenizer,
                                  WordCounter counter,
                                  WordFrequencySorter sorter,
                                  Reporter reporter) {
        this.reader = reader;
        this.tokenizer = tokenizer;
        this.counter = counter;
        this.sorter = sorter;
        this.reporter = reporter;
    }

    public void run() {
        LOGGER.info("Starting simple word frequency analysis...");

        try {
            tokenizer.tokenize(reader, counter::add);
            var frequencies = sorter.sort(counter.snapshot());
            reporter.report(frequencies);
            LOGGER.info("Word frequency analysis completed.");
        } catch (Exception e) {
            LOGGER.error("Error during word frequency analysis", e);
            throw e;
        }
    }

}