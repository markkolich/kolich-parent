package foobar;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A test class, and each test method, is named for what it tests and ends in "Test". Every line
 * marked "Violation" must be reported by the rules it names, and by no others.
 */
public final class InputPmdTestNames { // Violation: ClassNamingConventions

    @Test
    public void foobarTest() throws Exception {
        assertTrue(true);
    }

    @Test
    public void testFoobar() throws Exception { // Violation: MethodNamingConventions
        assertTrue(true);
    }

}
