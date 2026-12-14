package foobar;

public final class InputParagraphLength {

    private String a_;
    private String b_;
    private String c_;
    private String d_;
    private String e_;
    private String f_;
    private String g_;

    public InputParagraphLength(
            final String a,
            final String b,
            final String c,
            final String d,
            final String e,
            final String f,
            final String g) {
        // A run of assignments is one step, however long.
        a_ = a;
        b_ = b;
        c_ = c;
        d_ = d;
        e_ = e;
        f_ = f;
        g_ = g;
    }

    public void fiveStepsAreFine() {
        final String foobar = "foobar";
        LOG.info("Foobar: {}", foobar);
        a_ = foobar;
        foobar(foobar);
        if (a_ == null) {
            return;
        }
    }

    public void sixStepsAreNot() {
        final String foobar = "foobar";
        LOG.info("Foobar: {}", foobar);
        a_ = foobar;
        foobar(foobar);
        if (a_ == null) {
            return;
        }
        sb_.append(foobar); // violation
    }

    public void callsOnOneReceiverAreOneStep() {
        final StringBuilder sb = new StringBuilder();
        sb.append("a");
        sb.append("b");
        sb.append("c");
        sb.append("d").append("e");
        sb.append("f");
        LOG.info("Foobar: {}", sb);
    }

    public void unqualifiedCallsAreOneStep() {
        checkNotNull(a_, "A cannot be null.");
        checkNotNull(b_, "B cannot be null.");
        checkState(!c_.isEmpty(), "C cannot be empty.");
        checkNotNull(d_, "D cannot be null.");
        checkNotNull(e_, "E cannot be null.");
        checkNotNull(f_, "F cannot be null.");
    }

    public void alternatingKindsEachCountAndAreReportedOncePerParagraph() {
        final String a = "a";
        foobar(a);
        final String b = "b";
        foobar(b);
        final String c = "c";
        foobar(c); // violation
        final String d = "d";
        foobar(d);
    }

    public void callsOnDifferentReceiversAreDifferentSteps() {
        a_.trim();
        b_.trim();
        c_.trim();
        d_.trim();
        e_.trim();
        f_.trim(); // violation
    }

    public void anEmptyLineStartsANewParagraph() {
        final String a = "a";
        foobar(a);
        a_ = a;
        LOG.info("Foobar: {}", a);

        final String b = "b";
        foobar(b);
        b_ = b;
        LOG.info("Foobar: {}", b);
    }

    public void aCommentDoesNotStartANewParagraph() {
        final String a = "a";
        foobar(a);
        LOG.info("Foobar: {}", a);
        // Not an empty line.
        a_ = a;
        if (a_ == null) {
            return;
        }
        sb_.append(a); // violation
    }

    public void aNestedBlockIsCountedOnItsOwn() {
        if (a_ == null) {
            final String a = "a";
            foobar(a);
            final String b = "b";
            foobar(b);
            final String c = "c";
            foobar(c); // violation
        }
    }

    public void aChainStartingFromNewIsAStepOfItsOwn() {
        new StringBuilder().append("a");
        new StringBuilder().append("b");
        new StringBuilder().append("c");
        new StringBuilder().append("d");
        new StringBuilder().append("e");
        new StringBuilder().append("f"); // violation
    }

}
