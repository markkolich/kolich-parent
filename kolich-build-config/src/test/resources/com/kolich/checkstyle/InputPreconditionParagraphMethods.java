package foobar;

import java.util.Objects;

import static com.google.common.base.Preconditions.checkNotNull;

public final class InputPreconditionParagraphMethods {

    public String aConfiguredMethodIsAPrecondition(
            final String foobar) {
        Objects.requireNonNull(foobar);
        return foobar.trim(); // violation
    }

    public String aDefaultMethodNoLongerIs(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        return foobar.trim();
    }

}
