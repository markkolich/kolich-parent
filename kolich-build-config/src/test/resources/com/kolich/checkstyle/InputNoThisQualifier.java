package foobar;

public final class InputNoThisQualifier {

    private final String path_;

    public InputNoThisQualifier(
            final String path) {
        path_ = path;
    }

    public String foobar() {
        final String path = this.path_; // violation
        final String again =
                // A comment above an expression does not hide it.
                this.path_; // violation
        return path_;
    }

}
