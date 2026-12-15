package foobar;

public final class InputStaticImportAssertions {

    @Test
    public void foobarTest() throws Exception {
        assertEquals("foobar", foobar());
        Assertions.assertEquals("foobar", foobar()); // violation
        Assertions.assertTrue(true); // violation
        org.junit.jupiter.api.Assertions.assertNull(null); // violation
        Assumptions.assumeTrue(true);
    }

}
