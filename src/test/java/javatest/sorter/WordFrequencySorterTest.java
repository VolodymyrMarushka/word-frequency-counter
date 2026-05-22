package javatest.sorter;

import javatest.counter.WordFrequency;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class WordFrequencySorterTest {

    @Test
    void shouldThrowNullPointerExceptionWhenComparatorIsNull() {
        assertThrows(NullPointerException.class,
                () -> WordFrequencySorter.by(null));
    }

    @Test
    void shouldReturnEmptyListWhenInputIsEmpty() {
        WordFrequencySorter sorter = WordFrequencySorter.countDescThenAlpha();

        List<WordFrequency> result = sorter.sort(List.of());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnUnmodifiableListWhenSorting() {
        WordFrequencySorter sorter = WordFrequencySorter.alphabetical();
        List<WordFrequency> result = sorter.sort(
                List.of(new WordFrequency("a", 1))
        );

        Executable action = () -> result.add(new WordFrequency("b", 2));

        assertThrows(UnsupportedOperationException.class, action);
    }

    @Test
    void shouldSortByCountDescendingAndAlphabeticallyWhenCountsEqual() {
        WordFrequencySorter sorter = WordFrequencySorter.countDescThenAlpha();
        List<WordFrequency> result = sorter.sort(List.of(
                new WordFrequency("zebra", 5),
                new WordFrequency("ant", 5),
                new WordFrequency("bear", 3),
                new WordFrequency("cat", 1)
        ));

        assertEquals(List.of(
                new WordFrequency("ant", 5),
                new WordFrequency("zebra", 5),
                new WordFrequency("bear", 3),
                new WordFrequency("cat", 1)
        ), result);
    }

    @Test
    void shouldSortByCountAscendingAndAlphabeticallyWhenCountsEqual() {
        WordFrequencySorter sorter = WordFrequencySorter.countAscThenAlpha();
        List<WordFrequency> result = sorter.sort(List.of(
                new WordFrequency("banana", 2),
                new WordFrequency("apple", 2),
                new WordFrequency("cherry", 2)
        ));

        assertEquals(List.of(
                new WordFrequency("apple", 2),
                new WordFrequency("banana", 2),
                new WordFrequency("cherry", 2)
        ), result);
    }

    @Test
    void shouldSortAlphabeticallyIgnoringCounts() {
        WordFrequencySorter sorter = WordFrequencySorter.alphabetical();
        List<WordFrequency> result = sorter.sort(List.of(
                new WordFrequency("zebra", 10),
                new WordFrequency("apple", 1),
                new WordFrequency("mango", 5)
        ));

        assertEquals(List.of(
                new WordFrequency("apple", 1),
                new WordFrequency("mango", 5),
                new WordFrequency("zebra", 10)
        ), result);
    }

    @Test
    void shouldApplyCustomComparatorCorrectly() {
        WordFrequencySorter sorter = WordFrequencySorter.by(
                Comparator.comparingInt(wf -> wf.word().length())
        );
        List<WordFrequency> result = sorter.sort(List.of(
                new WordFrequency("hi", 1),
                new WordFrequency("hello", 1),
                new WordFrequency("hey", 1)
        ));

        assertEquals(
                List.of("hi", "hey", "hello"),
                result.stream().map(WordFrequency::word).toList()
        );
    }

    static Stream<Arguments> countStrategies() {
        List<WordFrequency> input = List.of(
                new WordFrequency("a", 1),
                new WordFrequency("b", 3),
                new WordFrequency("c", 2)
        );

        return Stream.of(
                Arguments.of(
                        input,
                        WordFrequencySorter.countDescThenAlpha(),
                        List.of(
                                new WordFrequency("b", 3),
                                new WordFrequency("c", 2),
                                new WordFrequency("a", 1)
                        )
                ),
                Arguments.of(
                        input,
                        WordFrequencySorter.countAscThenAlpha(),
                        List.of(
                                new WordFrequency("a", 1),
                                new WordFrequency("c", 2),
                                new WordFrequency("b", 3)
                        )
                )
        );
    }

    @ParameterizedTest
    @MethodSource("countStrategies")
    void shouldApplyCountBasedStrategiesCorrectly(
            List<WordFrequency> input,
            WordFrequencySorter sorter,
            List<WordFrequency> expected
    ) {
        assertEquals(expected, sorter.sort(input));
    }
}
