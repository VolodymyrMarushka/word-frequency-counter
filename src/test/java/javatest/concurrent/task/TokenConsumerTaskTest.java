package javatest.concurrent.task;

import javatest.concurrent.queue.PoisonPill;
import javatest.concurrent.queue.TokenQueue;
import javatest.counter.WordCounter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenConsumerTaskTest {

    private TokenConsumerTask task;

    @Mock
    private TokenQueue queue;

    @Mock
    private WordCounter counter;

    @BeforeEach
    void setUp() {
        task = new TokenConsumerTask(queue, counter);
    }

    @Test
    void shouldConsumeAllTokensUntilPoisonPillWhenRunning() throws InterruptedException {
        when(queue.take())
                .thenReturn("word1")
                .thenReturn("word2")
                .thenReturn(PoisonPill.VALUE);

        task.run();

        InOrder inOrder = inOrder(queue, counter);
        inOrder.verify(queue).take();
        inOrder.verify(counter).add("word1");

        inOrder.verify(queue).take();
        inOrder.verify(counter).add("word2");

        inOrder.verify(queue).take();

        verify(counter, never()).add(PoisonPill.VALUE);
    }

    @Test
    void shouldStopImmediatelyWhenFirstTokenIsPoisonPill() throws InterruptedException {
        when(queue.take()).thenReturn(PoisonPill.VALUE);

        task.run();

        verify(queue).take();
        verify(counter, never()).add(anyString());
    }

    @Test
    void shouldNotProcessPoisonPillAsNormalTokenWhenEncountered() throws InterruptedException {
        when(queue.take())
                .thenReturn("word")
                .thenReturn(PoisonPill.VALUE);

        task.run();

        verify(counter).add("word");
        verify(counter, never()).add(PoisonPill.VALUE);
    }

    @Test
    void shouldCallQueueRepeatedlyUntilPoisonPillIsReceived() throws InterruptedException {
        when(queue.take())
                .thenReturn("w1")
                .thenReturn("w2")
                .thenReturn("w3")
                .thenReturn(PoisonPill.VALUE);

        task.run();

        verify(queue, times(4)).take();
        verify(counter, times(3)).add(anyString());
    }

    @Test
    void shouldPreserveOrderOfConsumedTokensWhenProcessing() throws InterruptedException {
        when(queue.take())
                .thenReturn("a")
                .thenReturn("b")
                .thenReturn(PoisonPill.VALUE);

        task.run();

        InOrder inOrder = inOrder(counter);
        inOrder.verify(counter).add("a");
        inOrder.verify(counter).add("b");
    }

    @Test
    void shouldHandleInterruptedExceptionAndStopProcessing() throws InterruptedException {
        when(queue.take()).thenThrow(new InterruptedException());

        task.run();

        verify(queue).take();
        verify(counter, never()).add(anyString());
        assertTrue(Thread.currentThread().isInterrupted());
    }

    @Test
    void shouldCompleteSuccessfullyWithoutThrowingExceptionWhenProcessingValidStream() throws InterruptedException {
        when(queue.take())
                .thenReturn("word")
                .thenReturn(PoisonPill.VALUE);

        assertDoesNotThrow(() -> task.run());
        verify(counter).add("word");
    }
}
