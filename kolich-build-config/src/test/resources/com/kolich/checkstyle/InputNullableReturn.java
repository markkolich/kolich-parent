package foobar;

import javax.annotation.CheckForNull;
import javax.annotation.Nullable;

public final class InputNullableReturn {

    private String foobar_;

    public String returnsNull() { // violation
        if (foobar_ == null) {
            return null;
        }

        return foobar_;
    }

    @Nullable
    public String annotatedNullable() {
        return null;
    }

    @CheckForNull
    public String annotatedCheckForNull() {
        return null;
    }

    @javax.annotation.Nullable
    public String annotatedWithAQualifiedName() {
        return null;
    }

    @Nullable
    @Override
    public String annotatedBeforeAnotherAnnotation() {
        return null;
    }

    public String returnsNullFromAConditional() { // violation
        return foobar_.isEmpty() ? null : foobar_;
    }

    public String returnsNullFromANestedConditional() { // violation
        return foobar_.isEmpty() ? foobar_ : foobar_.isBlank() ? foobar_ : null;
    }

    public String aNullTestInTheConditionIsNotANullResult() {
        return foobar_ == null ? "" : foobar_;
    }

    public String returnsNullFromACatch() { // violation
        try {
            return foobar_.trim();
        } catch (final Exception e) {
            return null;
        }
    }

    public Supplier<String> aLambdaThatReturnsNullIsLeftToTheLambda() {
        return () -> {
            return null;
        };
    }

    public Callable<String> anAnonymousClassIsCheckedOnItsOwn() {
        return new Callable<String>() {
            @Override
            public String call() { // violation
                return null;
            }
        };
    }

    public void aVoidMethod() {
        return;
    }

    public abstract String anAbstractMethodHasNoBody();

}
