package foobar;

public final class InputReturnParagraphMaxThree {

    private String foobar_;

    public String twoStatementsThenReturn() {
        final String foobar = foobar_.trim();
        final String barfoo = foobar.strip();
        return barfoo;
    }

    public String threeStatementsThenReturn() {
        final String foobar = foobar_.trim();
        final String barfoo = foobar.strip();
        final String bazfoo = barfoo.toLowerCase();
        return bazfoo; // violation
    }

}
