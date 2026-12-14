package foobar;

public final class InputReturnParagraph {

    private String foobar_;

    public String returnAlone() {
        return foobar_;
    }

    public String oneStatementThenReturn() {
        final String foobar = foobar_.trim();
        return foobar;
    }

    public String declaredThenReturnedAfterAnEarlierParagraph() {
        checkNotNull(foobar_, "Foobar cannot be null.");

        final String foobar = foobar_.trim();
        return foobar;
    }

    public String twoStatementsThenReturn() {
        final String foobar = foobar_.trim();
        final String barfoo = foobar.strip();
        return barfoo; // violation
    }

    public String returnInItsOwnParagraph() {
        final String foobar = foobar_.trim();
        final String barfoo = foobar.strip();

        return barfoo;
    }

    public String aCommentAboveTheReturnIsFine() {
        final String foobar = foobar_.trim();
        final String barfoo = foobar.strip();

        // Why this is the value to return.
        return barfoo;
    }

    public String aCommentDoesNotEndAParagraph() {
        final String foobar = foobar_.trim();
        // Not an empty line.
        final String barfoo = foobar.strip();
        return barfoo; // violation
    }

    public String aStatementOverSeveralLinesCountsOnce() {
        final String foobar = foobar_
                .trim()
                .strip();
        return foobar;
    }

    public Builder setFoobar(
            final String foobar) {
        checkState(!foobar.isEmpty(), "Foobar cannot be empty.");
        foobar_ = foobar;
        return this; // violation
    }

    public String anEarlyReturnIsLeftAlone() {
        if (foobar_ == null) {
            final String foobar = "foobar";
            final String barfoo = foobar.strip();
            return barfoo;
        }

        return foobar_;
    }

    public void aMethodThatDoesNotEndInAReturnIsLeftAlone() {
        foobar();
        foobar();
        foobar();
    }

    public Runnable aLambdaBodyIsLeftAlone() {
        return () -> {
            final String foobar = foobar_.trim();
            final String barfoo = foobar.strip();
            return;
        };
    }

    public abstract String anAbstractMethodHasNoBody();

}
