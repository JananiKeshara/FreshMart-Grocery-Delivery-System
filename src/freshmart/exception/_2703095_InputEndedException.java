package freshmart.exception;

/** Thrown when the keyboard input ends (for example Ctrl+Z / Ctrl+D), so the program can exit. **/
public class _2703095_InputEndedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public _2703095_InputEndedException() {
        super("Input ended.");
    }
}
