package foobar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map; // Violation: UnnecessaryImport

/**
 * PMD's code style. Every line marked "Violation" must be reported by the rules it names, and by no
 * others.
 */
public final class InputPmdCodeStyle extends Object { // Violation: ExtendsObject

    private static final String lowerConstant = "foobar"; // Violation: FieldNamingConventions

    private static String mutableStatic; // Violation: FieldNamingConventions

    private final String noUnderscore; // Violation: FieldNamingConventions

    String packagePrivate_; // Violation: CommentDefaultAccessModifier

    /* default */ String commented_;

    public InputPmdCodeStyle(
            final String path) {
        noUnderscore = path;
        mutableStatic = path;
        packagePrivate_ = path;
        commented_ = path;
    }

    public List<String> diamond() {
        return new ArrayList<String>(); // Violation: UseDiamondOperator
    }

    public String notFinal(
            String path) { // Violation: MethodArgumentCouldBeFinal
        return path + lowerConstant;
    }

    public String localName() {
        final String Upper = noUnderscore; // Violation: LocalVariableNamingConventions

        return Upper;
    }

    public String braces(
            final boolean flag) {
        if (flag)
            return noUnderscore; // Violation: ControlStatementBraces

        return mutableStatic;
    }

    public int forLoop(
            final List<String> values) {
        int i = 0;
        for (; i < values.size();) { // Violation: ForLoopShouldBeWhileLoop
            i++;
        }

        return i;
    }

    public void unnecessaryReturn() {
        packagePrivate_ = commented_;
        return; // Violation: UnnecessaryReturn
    }

    public void unnecessarySemicolon() {
        packagePrivate_ = commented_;; // Violation: UnnecessarySemicolon
    }

    public void emptyControlStatement(
            final boolean flag) {
        if (flag) { // Violation: EmptyControlStatement
        }
    }

    public String Upper() { // Violation: MethodNamingConventions
        return noUnderscore;
    }

    public String late_; // Violation: FieldDeclarationsShouldBeAtStartOfClass

    public interface Modifiers {

        public String foobar(); // Violation: UnnecessaryModifier

    }

    public abstract static class Base { // Violation: ClassNamingConventions

        protected abstract String foobar();

    }

    public final class Inner {

        public String outer() {
            return InputPmdCodeStyle.this.noUnderscore;
        }

        public String inner() {
            return Inner.this.toString(); // Violation: UselessQualifiedThis
        }

    }

}
