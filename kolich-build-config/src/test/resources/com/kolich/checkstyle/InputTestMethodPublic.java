package foobar;

public final class InputTestMethodPublic {

    @Test
    public void publicTest() throws Exception {
    }

    @Test // violation
    void packagePrivateTest() throws Exception {
    }

    @ParameterizedTest // violation
    void parameterizedTest(
            final String foobar) throws Exception {
    }

    void helper() {
    }

}
