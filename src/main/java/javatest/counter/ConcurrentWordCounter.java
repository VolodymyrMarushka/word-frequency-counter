package javatest.counter;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public class ConcurrentWordCounter implements WordCounter {

    private final ConcurrentHashMap<String, LongAdder> counts = new ConcurrentHashMap<>();

    @Override
    public void add(String word) {
        String normalized = word.toLowerCase(Locale.ROOT);
        counts.computeIfAbsent(normalized, k -> new LongAdder()).increment();
    }

    @Override
    public List<WordFrequency> snapshot() {
        return counts.entrySet()
                .stream()
                .map(e -> new WordFrequency(e.getKey(), e.getValue().intValue()))
                .toList();
    }

}
