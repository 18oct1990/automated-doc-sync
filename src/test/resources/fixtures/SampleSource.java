/**
 * A well-documented sample class used as a test fixture.
 * This is the class-level Javadoc for SampleSource.
 */
public class SampleSource {

    /**
     * Returns a greeting message for the given name.
     *
     * @param name the person to greet
     * @return greeting string
     */
    public String greet(String name) {
        return "Hello, " + name;
    }

    /**
     * Computes the sum of two integers.
     *
     * @param a first operand
     * @param b second operand
     * @return sum of a and b
     */
    public int add(int a, int b) {
        return a + b;
    }

    // Private method — should NOT appear in output
    private void internalHelper() {
    }
}
