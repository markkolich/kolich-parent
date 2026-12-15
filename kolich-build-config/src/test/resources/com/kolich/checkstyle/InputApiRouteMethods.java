package foobar;

public final class InputApiRouteMethods {

    @Route(value = "^/api/v1/foobar$",
            methods = GET)
    public void namesItsMethods() {
    }

    @Route("^/api/v1/foobar$") // violation
    public void namesNoMethods() {
    }

    @Route(value = "^/api/v1/foobar/(?<path>[a-z]+)$") // violation
    public void namesNoMethodsEither() {
    }

    @Route("^/foobar$")
    public void aPageRouteMayRelyOnTheDefault() {
    }

}
