package foobar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * PMD's error-prone rules. Every line marked "Violation" must be reported by the rules it names,
 * and by no others.
 */
public final class InputPmdErrorProne { // Violation: MoreThanOneLogger

    private static final Logger LOG = LoggerFactory.getLogger(InputPmdErrorProne.class);

    private static final Logger OTHER = LoggerFactory.getLogger(InputPmdErrorProne.class);

    private final String path_;

    public InputPmdErrorProne(
            final String path) {
        path_ = path;
    }

    public int branchingLast(
            final List<String> values) {
        for (final String value : values) {
            OTHER.debug("Value: {}", value);
            break; // Violation: AvoidBranchingStatementAsLastInLoop
        }

        return values.size();
    }

    public BigDecimal decimal() {
        return new BigDecimal(0.1); // Violation: AvoidDecimalLiteralsInBigDecimalConstructor
    }

    public int unary(
            final int value) {
        return - -value; // Violation: AvoidMultipleUnaryOperators
    }

    public int octal() {
        return 010; // Violation: AvoidUsingOctalValues
    }

    public boolean brokenNullCheck(
            final String value) {
        return value != null || value.isEmpty(); // Violation: BrokenNullCheck
    }

    public void unusedReturnValue() {
        path_.trim(); // Violation: UnusedReturnValue
    }

    public Integer[] toArray(
            final List<Integer> values) {
        return (Integer[]) values.toArray(); // Violation: ClassCastExceptionWithToArray
    }

    public int floatIndex() {
        int total = 0;
        for (float f = 0; f < 10; f++) { // Violation: DontUseFloatTypeForLoopIndices
            total++;
        }

        return total;
    }

    public String emptyCatch() {
        try {
            return path_.substring(1);
        } catch (final IndexOutOfBoundsException e) {
        } // Violation above: EmptyCatchBlock

        try {
            return path_.substring(2);
        } catch (final IndexOutOfBoundsException e) {
            // A commented catch block says it is empty on purpose: allowed.
        }

        return path_;
    }

    public void logFormat() {
        LOG.info("Path: {}, {}", path_); // Violation: InvalidLogMessageFormat
    }

    public int jumbled() {
        int total = 0;
        for (int i = 0; i < 10; i++) {
            for (int k = 0; k < 20; i++) { // Violation: JumbledIncrementer
                total++;
            }
        }

        return total;
    }

    public boolean misplacedNullCheck(
            final String value) {
        return value.isEmpty() && value != null; // Violation: MisplacedNullCheck
    }

    @Override
    public boolean equals( // Violation: OverrideBothEqualsAndHashcode
            final Object other) {
        return other != null && path_.equals(other); // Violation: UnusedNullCheckInEquals
    }

    @SuppressWarnings("finally")
    public String finallyReturn() {
        try {
            return path_;
        } finally {
            return "foobar"; // Violation: ReturnFromFinallyBlock
        }
    }

    public String unconditional() {
        if (true) { // Violation: UnconditionalIfStatement
            return path_;
        }

        return "foobar";
    }

    public String conversion(
            final int value) {
        return new Integer(value).toString(); // Violation: UnnecessaryConversionTemporary, PrimitiveWrapperInstantiation
    }

}
