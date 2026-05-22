package javatest.tokenizer;

import javatest.reader.CharacterReader;
import javatest.reader.EndOfStreamException;

import java.util.Objects;
import java.util.function.Consumer;

public class AlphanumericTokenizer implements WordTokenizer {

    @Override
    public void tokenize(CharacterReader reader, Consumer<String> consumer) {
        Objects.requireNonNull(reader);
        Objects.requireNonNull(consumer);

        StringBuilder sb = new StringBuilder();
        while (true) {
            try {
                char c = reader.getNextChar();

                if (Character.isLetterOrDigit(c)) {
                    sb.append(c);
                } else {
                    emitIfNotEmpty(sb, consumer);
                }
            } catch (EndOfStreamException e) {
                break;
            }
        }

        emitIfNotEmpty(sb, consumer);

    }

    private void emitIfNotEmpty(StringBuilder sb, Consumer<String> consumer) {
        if (!sb.isEmpty()) {
            consumer.accept(sb.toString());
            sb.setLength(0);
        }
    }

}
