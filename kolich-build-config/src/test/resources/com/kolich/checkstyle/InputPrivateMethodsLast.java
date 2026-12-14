package foobar;

public final class InputPrivateMethodsLast {

    private final String foobar_;

    public InputPrivateMethodsLast() {
        foobar_ = "foobar";
    }

    public String publicFirst() {
        return helper();
    }

    protected String thenProtected() {
        return helper();
    }

    String thenPackagePrivate() {
        return helper();
    }

    public Runnable anAnonymousClassIsLeftAlone() {
        return new Runnable() {
            private void helper() {
            }

            @Override
            public void run() {
                helper();
            }
        };
    }

    private String helper() {
        return foobar_;
    }

    public String publicAfterAPrivateMethod() { // violation
        return foobar_;
    }

    private static String anotherHelper() {
        return "foobar";
    }

    static String packagePrivateAfterAPrivateMethod() { // violation
        return "foobar";
    }

    private static final class Nested {

        private String helper() {
            return "foobar";
        }

        public String aNestedClassIsCheckedOnItsOwn() { // violation
            return "foobar";
        }

    }

    public enum Foobar {

        FOO;

        private String helper() {
            return "foobar";
        }

        public String anEnumIsChecked() { // violation
            return "foobar";
        }

    }

    public record Barfoo(String barfoo) {

        private String helper() {
            return barfoo;
        }

        public String aRecordIsChecked() { // violation
            return helper();
        }

    }

}
