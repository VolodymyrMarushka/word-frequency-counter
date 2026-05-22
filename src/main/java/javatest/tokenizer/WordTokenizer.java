package javatest.tokenizer;

import javatest.reader.CharacterReader;

import java.util.function.Consumer;

public interface WordTokenizer {

    void tokenize(CharacterReader reader, Consumer<String> consumer);
}
