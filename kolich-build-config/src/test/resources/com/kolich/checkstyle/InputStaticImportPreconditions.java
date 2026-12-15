package foobar;

public final class InputStaticImportPreconditions {

    public void foobar(
            final String path) {
        checkNotNull(path, "Path cannot be null.");
        Preconditions.checkNotNull(path, "Path cannot be null."); // violation
        // A comment above a call does not hide it.
        Preconditions.checkState(path.isEmpty(), "Path must be empty."); // violation
    }

}
