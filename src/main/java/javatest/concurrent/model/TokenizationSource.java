package javatest.concurrent.model;

import javatest.reader.CharacterReader;
import javatest.tokenizer.WordTokenizer;

public record TokenizationSource(CharacterReader reader, WordTokenizer tokenizer) {
}