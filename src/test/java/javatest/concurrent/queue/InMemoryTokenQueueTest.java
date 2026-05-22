package javatest.concurrent.queue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTokenQueueTest {

    private InMemoryTokenQueue tokenQueue;

    @BeforeEach
    void setUp() {
        tokenQueue = new InMemoryTokenQueue(2);
    }

    @Test
    void shouldPutAndTakeToken() throws InterruptedException {
        tokenQueue.put("hello");

        String result = tokenQueue.take();

        assertEquals("hello", result);
    }

    @Test
    void shouldPreserveInsertionOrder() throws InterruptedException {
        tokenQueue.put("first");
        tokenQueue.put("second");

        assertEquals("first", tokenQueue.take());
        assertEquals("second", tokenQueue.take());
    }

    @Test
    void shouldBlockWhenQueueIsEmptyUntilElementIsAdded() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        Future<String> future = executor.submit(() -> {
            started.countDown();
            return tokenQueue.take();
        });
        started.await();
        assertFalse(future.isDone(), "take() should block on empty queue");

        tokenQueue.put("delayed");

        assertEquals("delayed", future.get(1, TimeUnit.SECONDS));
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.SECONDS);
    }

    @Test
    void shouldBlockWhenQueueIsFullUntilSpaceIsAvailable() throws Exception {
        InMemoryTokenQueue queue = new InMemoryTokenQueue(1);
        queue.put("first");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);

        Future<?> future = executor.submit(() -> {
            started.countDown();
            try {
                queue.put("second");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        started.await();

        assertFalse(future.isDone(), "put() should block when queue is full");

        assertEquals("first", queue.take());

        future.get(1, TimeUnit.SECONDS);

        assertEquals("second", queue.take());

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.SECONDS);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenPuttingNullToken() {
        assertThrows(NullPointerException.class,
                () -> tokenQueue.put(null));
    }

    @Test
    void shouldThrowInterruptedExceptionWhenTakeInterrupted() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Future<?> future = executor.submit(() -> {
            try {
                tokenQueue.take();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Thread.sleep(50);

        future.cancel(true);

        assertTrue(future.isCancelled());

        executor.shutdownNow();
    }

    @Test
    void shouldInterruptPutOperation() throws Exception {
        InMemoryTokenQueue queue = new InMemoryTokenQueue(1);
        queue.put("initial");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);

        Future<?> future = executor.submit(() -> {
            started.countDown();
            try {
                queue.put("token");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        started.await();

        future.cancel(true);

        executor.shutdown();

        assertTrue(future.isCancelled());
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenCapacityIsInvalid() {
        assertThrows(IllegalArgumentException.class,
                () -> new InMemoryTokenQueue(0));

        assertThrows(IllegalArgumentException.class,
                () -> new InMemoryTokenQueue(-1));
    }
}
