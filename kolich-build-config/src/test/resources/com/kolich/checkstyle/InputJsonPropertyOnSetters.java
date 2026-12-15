package foobar;

@JsonDeserialize(builder = InputJsonPropertyOnSetters.Builder.class)
public interface InputJsonPropertyOnSetters {

    @JsonProperty("path")
    String getPath();

    final class Builder {

        private String path_;

        @JsonProperty("path")
        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

        public Builder setSize( // violation
                final long size) {
            return this;
        }

        @JsonIgnore
        public Builder setMapper(
                final ObjectMapper mapper) {
            return this;
        }

        public InputJsonPropertyOnSetters build() {
            return null;
        }

    }

}
