package foobar;

public final class InputParagraphLengthMaxTwo {

    private String a_;

    public void twoStepsAreFine() {
        final String a = "a";
        foobar(a);
    }

    public void threeStepsAreNot() {
        final String a = "a";
        foobar(a);
        a_ = a; // violation
    }

}
