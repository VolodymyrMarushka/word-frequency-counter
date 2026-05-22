package javatest.tokenizer;

import javatest.reader.CharacterReader;
import javatest.reader.EndOfStreamException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlphanumericTokenizerTest {

    private AlphanumericTokenizer tokenizer;

    @Mock
    private CharacterReader reader;

    @Mock
    private Consumer<String> consumer;

    @BeforeEach
    void setUp() {
        tokenizer = new AlphanumericTokenizer();
    }

    @Test
    void shouldThrowNullPointerExceptionWhenReaderIsNull() {
        assertThrows(NullPointerException.class,
                () -> tokenizer.tokenize(null, consumer));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenConsumerIsNull() {
        assertThrows(NullPointerException.class,
                () -> tokenizer.tokenize(reader, null));
    }

    static Stream<Arguments> tokenizationCases() {
        return Stream.of(
                Arguments.of("hello", List.of("hello")),
                Arguments.of("abc123", List.of("abc123")),
                Arguments.of("  word  ", List.of("word"))
        );
    }

    @ParameterizedTest
    @MethodSource("tokenizationCases")
    void shouldTokenizeCorrectly(String input, List<String> expectedTokens) {
        stub(input);

        tokenizer.tokenize(reader, consumer);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(consumer, times(expectedTokens.size())).accept(captor.capture());

        assertEquals(expectedTokens, captor.getAllValues());
    }

    @Test
    void shouldTokenizeMultipleWordsSeparatedByDelimiters() {
        stub("hello world test");

        tokenizer.tokenize(reader, consumer);

        InOrder inOrder = inOrder(consumer);
        inOrder.verify(consumer).accept("hello");
        inOrder.verify(consumer).accept("world");
        inOrder.verify(consumer).accept("test");
    }

    @Test
    void shouldIgnoreConsecutiveDelimitersAndNotEmitEmptyTokens() {
        stub("word   another");

        tokenizer.tokenize(reader, consumer);

        InOrder inOrder = inOrder(consumer);
        inOrder.verify(consumer).accept("word");
        inOrder.verify(consumer).accept("another");
        verify(consumer, never()).accept("");
    }

    @Test
    void shouldHandleEmptyStreamWithoutEmittingTokens() {
        when(reader.getNextChar()).thenThrow(new EndOfStreamException());

        tokenizer.tokenize(reader, consumer);

        verifyNoInteractions(consumer);
    }

    @Test
    void shouldPreserveTokenOrder() {
        stub("first-second");

        tokenizer.tokenize(reader, consumer);

        InOrder inOrder = inOrder(consumer);
        inOrder.verify(consumer).accept("first");
        inOrder.verify(consumer).accept("second");
        inOrder.verifyNoMoreInteractions();
    }

    private void stub(String input) {
        char[] chars = input.toCharArray();

        OngoingStubbing<Character> stub = when(reader.getNextChar());

        for (char c : chars) {
            stub = stub.thenReturn(c);
        }

        stub.thenThrow(new EndOfStreamException());
    }
}