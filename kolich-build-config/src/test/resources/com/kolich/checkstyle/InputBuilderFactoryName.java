package foobar;

public interface InputBuilderFactoryName {

    final class Builder {

        private String path_;

        public static Builder fromPath(
                final String path) {
            return new Builder().setPath(path);
        }

        public static InputBuilderFactoryName.Builder fromFoobar(
                final InputBuilderFactoryName foobar) {
            return new Builder();
        }

        public static Builder of( // violation
                final String path) {
            return new Builder().setPath(path);
        }

        public static InputBuilderFactoryName.Builder copyOf( // violation
                final InputBuilderFactoryName foobar) {
            return new Builder();
        }

        public static String describe(
                final String path) {
            return path;
        }

        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

    }

}
