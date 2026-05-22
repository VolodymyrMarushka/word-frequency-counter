package javatest.counter;

import java.util.*;

public class SimpleWordCounter implements WordCounter {

    private final Map<String, Integer> counts = new HashMap<>();

    @Override
    public void add(String word) {
        Objects.requireNonNull(word, "Word must not be null");

        String normalized = word.toLowerCase(Locale.ROOT);
        counts.put(normalized, counts.getOrDefault(normalized, 0) + 1);
    }

    @Override
    public List<WordFrequency> snapshot() {
        return counts.entrySet().stream()
                .map(e -> new WordFrequency(e.getKey(), e.getValue()))
                .toList();
    }

}
