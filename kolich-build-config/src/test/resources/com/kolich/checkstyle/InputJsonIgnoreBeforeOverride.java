package foobar;

public interface InputJsonIgnoreBeforeOverride {

    @JsonIgnore
    @Override
    default int getStatus() {
        return 200;
    }

    @Override
    @JsonIgnore // violation
    default String getContentType() {
        return "application/json";
    }

    @Nullable
    @Override
    @JsonIgnore // violation
    default String getCharset() {
        return null;
    }

    @JsonIgnore
    Builder toBuilder();

}
