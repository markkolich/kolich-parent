package foobar;

public final class InputNoLogConcatenation {

    public void foobar(
            final String path) {
        LOG.warn("Failed to get foobar: {}", path);
        LOG.warn("Failed to get foobar: " + path); // violation
        // A comment above a call does not hide it.
        LOG.warn("Failed to get foobar: " + path); // violation
        LOG.warn("Failed to get " + "foobar.");
    }

}
