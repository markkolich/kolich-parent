package foobar;

public final class InputNoTodoComment {

    // TODO: handle the empty case. // violation
    // FIXME later. // violation
    // XXX // violation
    // TODOS and Todo are words, not markers.
    private static final String NOT_A_COMMENT = "TODO";

    /* FIXME */ // violation
    public void foobar() {
    }

}
