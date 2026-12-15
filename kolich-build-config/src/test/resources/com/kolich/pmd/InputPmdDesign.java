package foobar;

/**
 * PMD's design rules. Every line marked "Violation" must be reported by the rules it names, and by
 * no others.
 */
public final class InputPmdDesign {

    private String path_; // Violation: ImmutableField

    protected String exposed_; // Violation: ProtectedMemberInFinalClass

    public InputPmdDesign(
            final String path) {
        path_ = path;
        exposed_ = path;
    }

    public String collapsible(
            final boolean first,
            final boolean second) {
        if (first) {
            if (second) { // Violation: CollapsibleIfStatements
                return path_;
            }
        }

        return exposed_;
    }

    public void rawException() {
        throw new RuntimeException("Failed to get foobar."); // Violation: AvoidThrowingRawExceptionTypes
    }

    public void nullPointer() {
        throw new NullPointerException("Path cannot be null."); // Violation: AvoidThrowingNullPointerException
    }

    @Override
    public String toString() { // Violation: UselessOverridingMethod
        return super.toString();
    }

}
