package foobar;

public final class InputNoStaticBuilderMethod {

    public static Builder builder() { // violation
        return new Builder();
    }

    public Builder builders() {
        return new Builder();
    }

    public static final class Builder {

        public Builder builder() {
            return this;
        }

    }

}
