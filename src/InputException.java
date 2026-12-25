/** Signals an invalid command line or input file. The message is shown to the user. */
public class InputException extends Exception {
    private static final long serialVersionUID = 1L;

    public InputException(String message) {
        super(message);
    }
}
