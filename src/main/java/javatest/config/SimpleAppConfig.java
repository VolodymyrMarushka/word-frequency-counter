package javatest.config;

import javatest.counter.SimpleWordCounter;
import javatest.counter.WordCounter;
import javatest.reader.CharacterReader;
import javatest.reader.impl.SimpleCharacterReader;
import javatest.report.ConsoleReporter;
import javatest.report.Reporter;
import javatest.sorter.WordFrequencySorter;
import javatest.tokenizer.AlphanumericTokenizer;
import javatest.tokenizer.WordTokenizer;

public class SimpleAppConfig {

    public CharacterReader characterReader() {
        return new SimpleCharacterReader();
    }

    public WordTokenizer tokenizer() {
        return new AlphanumericTokenizer();
    }

    public WordCounter wordCounter() {
        return new SimpleWordCounter();
    }

    public WordFrequencySorter sorter() {
        return WordFrequencySorter.countDescThenAlpha();
    }

    public Reporter reporter() {
        return new ConsoleReporter(System.out);
    }

}