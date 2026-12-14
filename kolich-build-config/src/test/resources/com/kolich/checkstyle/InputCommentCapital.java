package foobar;

public final class InputCommentCapital {

    // A comment on a field starts with a capital letter too.
    private String foobar_;

    // a lowercase comment on a field. // violation
    private String barfoo_;

    public void comments() {
        // A sentence starts with a capital letter.
        foobar();

        // a sentence that does not. // violation
        foobar();

        // The first line of a comment is checked,
        // and the lines after it continue its sentence.
        foobar();

        // timeRangeUpperBound is an identifier, and keeps its own case.
        foobar();

        // initialize() is a call, and keeps its own case.
        foobar();

        // https://example.com/foobar is a URL.
        foobar();

        // e.g. an abbreviation is not a plain word.
        foobar();

        // foobar();
        barfoo();

        foobar(); // a trailing comment is left alone

        // 2FA starts with a digit, not a letter.
        foobar();

        //
        foobar();

        // cast, as a single lowercase word followed by punctuation, is still a word. // violation
        foobar();
    }

}
