package foobar;

public final class InputSessionParameterLast {

    @Route("^/foobar/(?<path>[a-z]+)$")
    public FoobarResponse sessionLast(
            @Path("path") final String path,
            final Session session) {
        return null;
    }

    @Route("^/foobar/(?<path>[a-z]+)$")
    public void onlyTheRawResponseFollows(
            @Path("path") final String path,
            final Session session,
            final HttpResponse response,
            final AsyncContext context) {
    }

    @Route("^/foobar/(?<path>[a-z]+)$")
    public FoobarResponse sessionFirst(
            final Session session,
            @Path("path") final String path) { // violation
        return null;
    }

    public FoobarResponse notARoute(
            final Session session,
            final String path) {
        return null;
    }

}
