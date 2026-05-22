package javatest.sorter;

import javatest.counter.WordFrequency;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

final class ComparatorWordFrequencySorter implements WordFrequencySorter {

    static final WordFrequencySorter COUNT_DESC_THEN_ALPHA =
            new ComparatorWordFrequencySorter(
                    Comparator.<WordFrequency, Integer>comparing(WordFrequency::frequency)
                            .reversed()
                            .thenComparing(WordFrequency::word));

    static final WordFrequencySorter COUNT_ASC_THEN_ALPHA =
            new ComparatorWordFrequencySorter(
                    Comparator.comparingInt(WordFrequency::frequency)
                            .thenComparing(WordFrequency::word));

    static final WordFrequencySorter ALPHABETICAL =
            new ComparatorWordFrequencySorter(
                    Comparator.comparing(WordFrequency::word));

    private final Comparator<WordFrequency> comparator;

    ComparatorWordFrequencySorter(Comparator<WordFrequency> comparator) {
        this.comparator = Objects.requireNonNull(comparator, "Comparator must not be null");
    }

    @Override
    public List<WordFrequency> sort(List<WordFrequency> frequencies) {
        Objects.requireNonNull(frequencies);

        if (frequencies.isEmpty()) return List.of();

        return frequencies.stream()
                .sorted(comparator)
                .toList();
    }

}
