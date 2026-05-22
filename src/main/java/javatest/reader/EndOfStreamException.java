package javatest.reader;

/**
 * Represents the termination of a character stream
 *
 * @author Formpipe Software Limited
 */
public class EndOfStreamException extends RuntimeException {
    public EndOfStreamException() {
        super("End of character stream reached");
    }
}
