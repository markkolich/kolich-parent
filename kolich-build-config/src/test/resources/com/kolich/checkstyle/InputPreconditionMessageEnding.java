package foobar;

public final class InputPreconditionMessageEnding {

    public void foobar(
            final String path,
            final long size) {
        checkNotNull(path, "Path cannot be null.");
        checkArgument(path.matches("[a-z]+"), "Path must be lower case: %s", path);
        checkState(size >= 0L, "Size must be >= 0.");
        checkState(size >= 0L, "Size must be >= 0; was it set?");
        checkState(size >= 0L, "Size cannot be negative!");
        checkArgument(size > 0L, "Size must be > 0 (bytes)");

        checkNotNull(path, "Path cannot be null"); // violation
        checkArgument(size > 0L, "Size must be > 0 but was %s", size); // violation
        checkState(size >= 0L, "Size must be >= 0"); // violation
        checkNotNull(path, PATH_MESSAGE);
        other(path, "Not a precondition");
    }

}
