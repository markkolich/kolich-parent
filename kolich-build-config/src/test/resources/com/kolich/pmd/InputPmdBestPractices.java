package foobar;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PMD's best practices. Every line marked "Violation" must be reported by the rules it names, and
 * by no others.
 */
public final class InputPmdBestPractices implements Runnable {

    private final StringBuffer buffer_; // Violation: AvoidStringBufferField

    private final HashMap<String, String> map_; // Violation: LooseCoupling

    public InputPmdBestPractices(
            final StringBuffer buffer,
            final Map<String, String> map) {
        buffer_ = buffer;
        map_ = new HashMap<>(map);
    }

    public void run() { // Violation: MissingOverride
        System.out.println(buffer_); // Violation: SystemPrintln
    }

    public boolean resultSet(
            final ResultSet resultSet) throws Exception {
        resultSet.next(); // Violation: CheckResultSet

        return resultSet.getBoolean(1);
    }

    private String unusedParameter(
            final String used,
            final String other) { // Violation: UnusedFormalParameter
        return used + map_;
    }

    public String unusedLocal() {
        final String local = "foobar"; // Violation: UnusedLocalVariable

        return unusedParameter("foobar", "foobar");
    }

    public void printStackTrace() {
        try {
            run();
        } catch (final RuntimeException e) {
            e.printStackTrace(); // Violation: AvoidPrintStackTrace
        }
    }

    public String reassigned(
            String value) {
        value = value.trim(); // Violation: AvoidReassigningParameters

        return value;
    }

    public int defaultFirst(
            final int value) {
        switch (value) {
            default: // Violation: DefaultLabelNotLastInSwitch
                return 0;
            case 1:
                return 1;
        }
    }

    public int notExhaustive(
            final int value) {
        int result = 0;
        switch (value) { // Violation: NonExhaustiveSwitch
            case 1:
                result = 1;
                break;
            case 2:
                result = 2;
                break;
        }

        return result;
    }

    public int declarations() {
        final int first = 1, second = 2; // Violation: OneDeclarationPerLine

        return first + second;
    }

    public boolean size(
            final List<String> values) {
        return values.size() == 0; // Violation: UseCollectionIsEmpty
    }

    public int closed() throws Exception {
        final InputStream in = new FileInputStream("foobar");
        try { // Violation: UseTryWithResources
            return in.read();
        } finally {
            in.close();
        }
    }

    public int array(
            final String foobar,
            final String[] values) { // Violation: UseVarargs
        return values.length + foobar.length();
    }

    public void loop() {
        while (false) { // Violation: WhileLoopWithLiteralBoolean
            run();
        }
    }

    public Integer wrapper() {
        return new Integer(1); // Violation: PrimitiveWrapperInstantiation
    }

    public boolean literalsFirst(
            final String value) {
        return value.equals("foobar"); // Violation: LiteralsFirstInComparisons
    }

    public int loopVariable(
            final List<String> values) {
        int total = 0;
        for (String value : values) {
            value = value.trim(); // Violation: AvoidReassigningLoopVariables
            total += value.length();
        }

        return total;
    }

}
