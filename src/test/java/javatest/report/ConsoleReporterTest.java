package javatest.report;

import javatest.counter.WordFrequency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleReporterTest {

    private ByteArrayOutputStream buffer;
    private ConsoleReporter reporter;

    @BeforeEach
    void setUp() {
        buffer = new ByteArrayOutputStream();
        reporter = new ConsoleReporter(new PrintStream(buffer));
    }

    private String output() {
        return buffer.toString();
    }

    @Test
    void shouldPrintNoWordsMessageWhenInputIsEmpty() {
        reporter.report(List.of());

        assertTrue(output().contains("(no words found)"));
        assertFalse(output().contains("WORD"));
        assertFalse(output().contains("COUNT"));
    }

    @Test
    void shouldPrintHeaderAndWordsWhenInputIsNotEmpty() {
        reporter.report(List.of(new WordFrequency("hello", 1)));

        String out = output();

        assertTrue(out.contains("WORD"));
        assertTrue(out.contains("COUNT"));
        assertTrue(out.contains("hello"));
        assertTrue(out.contains("1"));
    }

    @Test
    void shouldPreserveInputOrderWhenReportingWords() {
        reporter.report(List.of(
                new WordFrequency("zebra", 1),
                new WordFrequency("ant", 2),
                new WordFrequency("mango", 3)
        ));

        List<String> lines = output().lines().toList();

        assertTrue(lines.get(1).contains("zebra"));
        assertTrue(lines.get(2).contains("ant"));
        assertTrue(lines.get(3).contains("mango"));
    }

    @Test
    void shouldIndentWordLinesWithTwoSpaces() {
        reporter.report(List.of(new WordFrequency("hello", 1)));

        String wordLine = output().lines().skip(1).findFirst().orElse("");

        assertTrue(wordLine.startsWith("  "));
    }

    @Test
    void shouldRenderWordAndFrequencyOnSameLine() {
        reporter.report(List.of(new WordFrequency("test", 42)));

        String wordLine = output().lines().skip(1).findFirst().orElse("");

        assertTrue(wordLine.contains("test"));
        assertTrue(wordLine.contains("42"));
    }

    @ParameterizedTest
    @MethodSource("variousInputs")
    void shouldRenderAllWordsAndCountsWhenGivenVariousInputs(List<WordFrequency> input) {
        reporter.report(input);

        String out = output();

        assertTrue(out.contains("WORD"));
        assertTrue(out.contains("COUNT"));

        for (WordFrequency wf : input) {
            assertTrue(out.contains(wf.word()));
            assertTrue(out.contains(String.valueOf(wf.frequency())));
        }
    }

    static Stream<List<WordFrequency>> variousInputs() {
        return Stream.of(
                List.of(new WordFrequency("a", 1)),
                List.of(new WordFrequency("very long word", 999)),
                List.of(new WordFrequency("x", 1), new WordFrequency("y", 2)),
                List.of(
                        new WordFrequency("one", 1),
                        new WordFrequency("two", 2),
                        new WordFrequency("three", 3)
                )
        );
    }
}
