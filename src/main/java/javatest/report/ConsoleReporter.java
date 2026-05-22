package javatest.report;

import javatest.counter.WordFrequency;

import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

public class ConsoleReporter implements Reporter {

    private static final String HEADER_FORMAT = "%-20s %s%n";
    private static final String ROW_FORMAT = "  %-20s %d%n";

    private final PrintStream out;

    public ConsoleReporter(PrintStream out) {
        this.out = Objects.requireNonNull(out, "PrintStream must not be null");
    }

    @Override
    public void report(List<WordFrequency> frequencies) {
        Objects.requireNonNull(frequencies);

        if (frequencies.isEmpty()) {
            out.println("  (no words found)");
            return;
        }
        out.printf(HEADER_FORMAT, "WORD", "COUNT");
        frequencies.forEach(wf ->
                out.printf(ROW_FORMAT, wf.word(), wf.frequency()));
    }

}
