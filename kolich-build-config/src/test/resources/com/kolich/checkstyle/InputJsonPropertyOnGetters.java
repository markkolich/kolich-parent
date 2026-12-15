package foobar;

@JsonDeserialize(builder = InputJsonPropertyOnGetters.Builder.class)
public interface InputJsonPropertyOnGetters {

    @JsonProperty("path")
    String getPath();

    @JsonIgnore
    ObjectMapper getMapper();

    @JsonProperty("hidden")
    boolean isHidden();

    String getSize(); // violation

    boolean isPrivate(); // violation

    default String getFullPath() {
        return "/" + getPath();
    }

    String describe();

    interface NotAnEntity {

        String getPath();

    }

}
