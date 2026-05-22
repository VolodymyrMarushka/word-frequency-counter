package javatest.concurrent.task;

import javatest.concurrent.queue.TokenQueue;
import javatest.reader.CharacterReader;
import javatest.tokenizer.WordTokenizer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenProducerTaskTest {

    private TokenProducerTask task;

    @Mock
    private TokenQueue queue;

    @Mock
    private CharacterReader reader;

    @Mock
    private WordTokenizer tokenizer;

    @BeforeEach
    void setUp() {
        task = new TokenProducerTask(queue, reader, tokenizer);
    }

    @Test
    void shouldCallTokenizerWithReaderAndConsumerWhenRunning() {
        doNothing().when(tokenizer).tokenize(eq(reader), any());

        task.run();

        verify(tokenizer).tokenize(eq(reader), any());
    }

    @Test
    void shouldPutTokensIntoQueueWhenTokenizerProducesWords() throws InterruptedException {
        doAnswer(invocation -> {
            Consumer<String> consumer = invocation.getArgument(1);
            consumer.accept("hello");
            consumer.accept("world");
            return null;
        }).when(tokenizer).tokenize(eq(reader), any(Consumer.class));

        task.run();

        verify(queue).put("hello");
        verify(queue).put("world");
    }

    @Test
    void shouldPutSingleTokenIntoQueueWhenTokenizerProducesOneWord() throws InterruptedException {
        doAnswer(invocation -> {
            Consumer<String> consumer = invocation.getArgument(1);
            consumer.accept("word");
            return null;
        }).when(tokenizer).tokenize(eq(reader), any());

        task.run();

        verify(queue).put("word");
    }

    @Test
    void shouldPreserveOrderWhenProducingTokensToQueue() throws InterruptedException {
        doAnswer(invocation -> {
            Consumer<String> consumer = invocation.getArgument(1);
            consumer.accept("a");
            consumer.accept("b");
            consumer.accept("c");
            return null;
        }).when(tokenizer).tokenize(eq(reader), any(Consumer.class));

        task.run();

        InOrder inOrder = inOrder(queue);

        inOrder.verify(queue).put("a");
        inOrder.verify(queue).put("b");
        inOrder.verify(queue).put("c");
    }

    @Test
    void shouldNotInteractWithQueueWhenTokenizerProducesNoTokens() {
        doNothing().when(tokenizer)
                .tokenize(eq(reader), any(Consumer.class));

        task.run();

        verifyNoInteractions(queue);
    }

    @Test
    void shouldHandleInterruptedExceptionWhenPuttingToQueue() throws InterruptedException {
        doAnswer(invocation -> {
            Consumer<String> consumer = invocation.getArgument(1);
            consumer.accept("word");
            return null;
        }).when(tokenizer).tokenize(eq(reader), any(Consumer.class));

        doThrow(new InterruptedException())
                .when(queue).put("word");

        assertThrows(RuntimeException.class, () -> task.run());

        verify(queue).put("word");
        assertTrue(Thread.currentThread().isInterrupted());
    }

    @Test
    void shouldCompleteSuccessfullyWhenProcessingValidTokens() throws InterruptedException {
        doAnswer(invocation -> {
            Consumer<String> consumer = invocation.getArgument(1);
            consumer.accept("word");
            return null;
        }).when(tokenizer).tokenize(eq(reader), any(Consumer.class));

        assertDoesNotThrow(() -> task.run());

        verify(queue).put("word");
    }
}
