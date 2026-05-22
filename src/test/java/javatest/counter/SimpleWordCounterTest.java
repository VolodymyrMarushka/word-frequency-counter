package javatest.counter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimpleWordCounterTest {

    private SimpleWordCounter counter;

    @BeforeEach
    void setUp() {
        counter = new SimpleWordCounter();
    }

    @Test
    void shouldThrowNullPointerExceptionWhenAddingNullWord() {
        assertThrows(NullPointerException.class, () -> counter.add(null));
    }

    @Test
    void shouldCountSingleWordWhenAdded() {
        counter.add("hello");

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(1, snapshot.size());
        assertEquals("hello", snapshot.getFirst().word());
        assertEquals(1, snapshot.getFirst().frequency());
    }

    @Test
    void shouldIncrementFrequencyWhenAddingDuplicateWord() {
        counter.add("hello");
        counter.add("hello");

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(1, snapshot.size());
        assertEquals(2, snapshot.getFirst().frequency());
    }

    @Test
    void shouldNormalizeWordsToLowerCaseWhenAdding() {
        counter.add("Java");
        counter.add("JAVA");
        counter.add("java");

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(1, snapshot.size());
        assertEquals("java", snapshot.getFirst().word());
        assertEquals(3, snapshot.getFirst().frequency());
    }

    @Test
    void shouldTrackMultipleDifferentWordsIndependently() {
        counter.add("hello");
        counter.add("world");
        counter.add("test");

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(3, snapshot.size());

        assertTrue(snapshot.contains(new WordFrequency("hello", 1)));
        assertTrue(snapshot.contains(new WordFrequency("world", 1)));
        assertTrue(snapshot.contains(new WordFrequency("test", 1)));
    }

    @Test
    void shouldReturnIndependentSnapshotInstancesWhenCalledMultipleTimes() {
        counter.add("hello");

        List<WordFrequency> snapshot1 = counter.snapshot();
        List<WordFrequency> snapshot2 = counter.snapshot();

        assertNotSame(snapshot1, snapshot2);
    }
}
