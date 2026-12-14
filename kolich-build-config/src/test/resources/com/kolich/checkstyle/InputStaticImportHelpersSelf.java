package foobar.util;

public final class FoobarUtils {

    // Cannot instantiate
    private FoobarUtils() {
    }

    public static String foobar(
            final String foobar) {
        return FoobarUtils.barfoo(foobar);
    }

    public static String barfoo(
            final String foobar) {
        return BarfooUtils.trim(foobar); // violation
    }

}
