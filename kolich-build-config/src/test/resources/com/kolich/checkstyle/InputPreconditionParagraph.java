package foobar;

import com.google.common.base.Preconditions;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

public final class InputPreconditionParagraph {

    private final String foobar_;

    public InputPreconditionParagraph(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        foobar_ = foobar; // violation
    }

    public InputPreconditionParagraph(
            final String foobar,
            final int barfoo) {
        this(foobar);
        checkArgument(barfoo > 0, "Barfoo must be positive.");

        LOG.info("Barfoo: {}", barfoo);
    }

    public InputPreconditionParagraph(
            final int barfoo) {
        super();
        checkArgument(barfoo > 0, "Barfoo must be positive.");
        foobar_ = "foobar"; // violation
    }

    public String followedByAnEmptyLine(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        checkState(!foobar.isEmpty(), "Foobar cannot be empty.");

        return foobar.trim();
    }

    public String notFollowedByAnEmptyLine(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        checkState(!foobar.isEmpty(), "Foobar cannot be empty.");
        return foobar.trim(); // violation
    }

    public String aQualifiedCallIsAPreconditionToo(
            final String foobar) {
        Preconditions.checkNotNull(foobar, "Foobar cannot be null.");
        return foobar.trim(); // violation
    }

    public String aCommentIsNotAnEmptyLine(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        // Not an empty line.
        return foobar.trim(); // violation
    }

    public void nothingButPreconditionsIsFine(
            final String foobar) {
        checkNotNull(foobar, "Foobar cannot be null.");
        checkState(!foobar.isEmpty(), "Foobar cannot be empty.");
    }

    public String aPreconditionLaterOnIsNotAnOpeningOne(
            final String foobar) {
        final String trimmed = foobar.trim();
        checkState(!trimmed.isEmpty(), "Foobar cannot be blank.");
        return trimmed;
    }

    public void aPreconditionInsideAnExpressionIsAnOrdinaryStatement(
            final String foobar) {
        final String checked = checkNotNull(foobar, "Foobar cannot be null.");
        LOG.info("Foobar: {}", checked);
    }

    public void otherCallsAreNotPreconditions(
            final String foobar) {
        validate(foobar);
        LOG.info("Foobar: {}", foobar);
    }

}
