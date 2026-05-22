package javatest.counter;

import java.util.List;

public interface WordCounter {

    void add(String word);

    List<WordFrequency> snapshot();
}
