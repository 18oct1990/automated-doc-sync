// Public class with NO Javadoc — should trigger a warning
public class EdgeCaseSource {

    // This string contains comment-like text that must NOT be mistaken for Javadoc
    private static final String TRICKY = "/** this looks like javadoc but is a string */";

    // Public method with NO Javadoc — should trigger a warning
    public void undocumentedMethod() {
    }

    // Private method — should be silently ignored
    private void privateMethod() {
    }
}
