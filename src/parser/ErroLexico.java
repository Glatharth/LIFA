package parser;

/**
 *
 * @author lisboa
 */
public class ErroLexico {
    private final String message;
    private final char character;

    public ErroLexico(String msg, char c) {
        this.message = msg;
        this.character = c;
    }
    
    @Override
    public String toString() {
        return String.format("\"Error: %s '%s'", message, character);
    }
}