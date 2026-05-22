package javatest.config;

import javatest.concurrent.model.TokenizationSource;
import javatest.concurrent.queue.InMemoryTokenQueue;
import javatest.concurrent.queue.TokenQueue;
import javatest.counter.ConcurrentWordCounter;
import javatest.counter.WordCounter;
import javatest.reader.impl.SlowCharacterReader;
import javatest.report.ConsoleReporter;
import javatest.report.Reporter;
import javatest.sorter.WordFrequencySorter;
import javatest.tokenizer.AlphanumericTokenizer;

import java.util.List;

public class ConcurrentAppConfig {

    public List<TokenizationSource> sources() {
        return List.of(
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer()),
                new TokenizationSource(new SlowCharacterReader(), new AlphanumericTokenizer())
        );
    }

    public TokenQueue wordQueue() {
        return new InMemoryTokenQueue(1000);
    }

    public WordCounter wordCounter() {
        return new ConcurrentWordCounter();
    }

    public WordFrequencySorter sorter() {
        return WordFrequencySorter.countDescThenAlpha();
    }

    public Reporter reporter() {
        return new ConsoleReporter(System.out);
    }

}

