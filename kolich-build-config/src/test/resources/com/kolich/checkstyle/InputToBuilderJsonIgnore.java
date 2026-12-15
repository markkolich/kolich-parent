package foobar;

public interface InputToBuilderJsonIgnore {

    @JsonProperty("path")
    String getPath();

    default Builder toBuilder() { // violation
        return new Builder();
    }

    interface Ignored {

        @JsonProperty("path")
        String getPath();

        @JsonIgnore
        default Builder toBuilder() {
            return new Builder();
        }

    }

    interface NotJson {

        String getPath();

        default Builder toBuilder() {
            return new Builder();
        }

    }

}
