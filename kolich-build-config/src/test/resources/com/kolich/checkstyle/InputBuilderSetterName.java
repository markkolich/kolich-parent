package foobar;

public interface InputBuilderSetterName {

    final class Builder {

        private String path_;

        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

        public Builder withPath( // violation
                final String path) {
            path_ = path;
            return this;
        }

        public Builder path( // violation
                final String path) {
            path_ = path;
            return this;
        }

        public static Builder fromPath(
                final String path) {
            return new Builder().setPath(path);
        }

        public String build() {
            return path_;
        }

    }

    final class NotABuilder {

        public NotABuilder withNothing() {
            return this;
        }

    }

}
