package foobar;

public final class InputUnpaddedBlock {

    private String foobar_;

    public void unpaddedIsFine() {
        foobar();
    }

    public void emptyLineAfterTheOpeningBrace() { // violation below

        foobar();
    }

    public void emptyLineBeforeTheClosingBrace() {
        foobar(); // violation below

    }

    public void bothEdgesAreReported() { // violation below

        foobar(); // violation below

    }

    public void emptyBlockHoldingOneEmptyLineIsReportedOnce() { // violation below

    }

    public void emptyBlockIsFine() {
    }

    public void anEmptyLineBeforeATrailingCommentIsFine() {
        foobar();

        // A note about what is deliberately not done here.
    }

    public void anEmptyLineAfterATrailingCommentIsNot() {
        foobar();

        // A note about what is deliberately not done here. // violation below

    }

    public void controlStatementBlocks() {
        if (foobar_ == null) {
            foobar(); // violation below

        } else { // violation below

            foobar();
        }

        for (final String foobar : foobars()) {
            foobar(foobar);
        }

        try { // violation below

            foobar();
        } finally {
            foobar();
        }
    }

    public void aWrappedConditionIsStillChecked() {
        if (foobar_ == null
                && foobar_.isEmpty()) { // violation below

            foobar();
        }
    }

    public void lambdaBody() {
        run(() -> { // violation below

            foobar();
        });
    }

    public void aOneLineBlockFollowedByAnEmptyLineIsFine() {
        run(() -> { foobar(); });

        foobar();
    }

    public void anonymousClassBody() {
        final Runnable runnable = new Runnable() { // violation below

            @Override
            public void run() {
                foobar();
            }
        };
    }

    public void switchCaseGroupsHaveNoBracesToCheck(
            final int foobar) {
        switch (foobar) {
            case 1:
                foobar();

                break;
            default:
                break;
        }
    }

    private static final class NestedTypeBodiesArePaddedAndLeftAlone {

        private String foobar_;

    }

}
