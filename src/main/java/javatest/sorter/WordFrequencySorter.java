package javatest.sorter;

import javatest.counter.WordFrequency;

import java.util.Comparator;
import java.util.List;

public interface WordFrequencySorter {

    List<WordFrequency> sort(List<WordFrequency> frequencies);

    static WordFrequencySorter countDescThenAlpha() {
        return ComparatorWordFrequencySorter.COUNT_DESC_THEN_ALPHA;
    }

    static WordFrequencySorter countAscThenAlpha() {
        return ComparatorWordFrequencySorter.COUNT_ASC_THEN_ALPHA;
    }

    static WordFrequencySorter alphabetical() {
        return ComparatorWordFrequencySorter.ALPHABETICAL;
    }

    static WordFrequencySorter by(Comparator<WordFrequency> comparator) {
        return new ComparatorWordFrequencySorter(comparator);
    }

}
