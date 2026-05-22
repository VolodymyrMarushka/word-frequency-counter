package javatest.report;

import javatest.counter.WordFrequency;

import java.util.List;

public interface Reporter {

    void report(List<WordFrequency> frequencies);
}
