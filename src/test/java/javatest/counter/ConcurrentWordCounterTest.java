package javatest.counter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrentWordCounterTest {

    private ConcurrentWordCounter counter;

    @BeforeEach
    void setUp() {
        counter = new ConcurrentWordCounter();
    }

    @Test
    void shouldThrowNullPointerExceptionWhenAddingNullWord() {
        assertThrows(NullPointerException.class, () -> counter.add(null));
    }

    @Test
    void shouldAggregateWordsCaseInsensitivelyWhenAdding() {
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

    @Test
    void shouldBeThreadSafeWhenAddingSameWordConcurrently() throws InterruptedException {
        int threads = 10;
        int perThread = 100;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < perThread; j++) {
                        counter.add("test");
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(1, snapshot.size());
        assertEquals(threads * perThread, snapshot.getFirst().frequency());
    }

    @Test
    void shouldBeThreadSafeWhenAddingDifferentWordsConcurrently() throws InterruptedException {
        int threads = 10;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int id = i;

            executor.submit(() -> {
                try {
                    counter.add("word1");
                    counter.add("word2");
                    counter.add("word " + id);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(threads + 2, snapshot.size());
        assertTrue(snapshot.contains(new WordFrequency("word1", threads)));
        assertTrue(snapshot.contains(new WordFrequency("word2", threads)));
    }

    @Test
    void shouldReturnConsistentSnapshotDuringConcurrentModifications() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch end = new CountDownLatch(5);

        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                try {
                    start.await();
                    for (int j = 0; j < 50; j++) {
                        counter.add("concurrent");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    end.countDown();
                }
            });
        }

        start.countDown();

        end.await();
        executor.shutdown();

        List<WordFrequency> finalSnapshot = counter.snapshot();

        assertEquals(1, finalSnapshot.size());
        assertEquals(250, finalSnapshot.getFirst().frequency());
    }

    @ParameterizedTest
    @ValueSource(strings = {"hello", "HELLO", "HeLLo"})
    void shouldNormalizeWordsToLowerCaseWhenAdding(String word) {
        counter.add(word);

        List<WordFrequency> snapshot = counter.snapshot();

        assertEquals(1, snapshot.size());
        assertEquals("hello", snapshot.getFirst().word());
    }

}
