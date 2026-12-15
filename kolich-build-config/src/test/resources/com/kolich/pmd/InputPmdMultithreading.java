package foobar;

import java.math.BigInteger;

/**
 * PMD's multithreading and performance rules. Every line marked "Violation" must be reported by
 * the rules it names, and by no others.
 */
public final class InputPmdMultithreading {

    private static Object mutable; // Violation: FieldNamingConventions

    private final Thread thread_;

    public InputPmdMultithreading(
            final Thread thread) {
        thread_ = thread;
    }

    public ThreadGroup group() {
        return new ThreadGroup("foobar"); // Violation: AvoidThreadGroup
    }

    public void run() {
        thread_.run(); // Violation: DontCallThreadRun
    }

    public static Object doubleChecked() { // Violation: DoubleCheckedLocking
        if (mutable == null) {
            synchronized (InputPmdMultithreading.class) {
                if (mutable == null) {
                    mutable = new Object();
                }
            }
        }

        return mutable;
    }

    public BigInteger one() {
        return new BigInteger("1"); // Violation: BigIntegerInstantiation
    }

}
