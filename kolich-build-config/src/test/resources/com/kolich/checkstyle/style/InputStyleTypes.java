/*
 * Copyright (c) 2026 Mark S. Kolich
 * https://mark.koli.ch
 *
 * Permission is hereby granted, free of charge, to any person
 * obtaining a copy of this software and associated documentation
 * files (the "Software"), to deal in the Software without
 * restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following
 * conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT
 * HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR
 * OTHER DEALINGS IN THE SOFTWARE.
 */

package foobar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;

/**
 * Types and their members. Every line marked "Violation" must be reported by the rules it names,
 * and by no others.
 */
public final class InputStyleTypes {

    public static final Logger LOG = LoggerFactory.getLogger(InputStyleTypes.class); // Violation: LoggerModifiers

    private final String path_;

    private final String assigned_ = "foobar"; // Violation: InstanceFieldAssignedInConstructor

    private final HashMap<String, String> map_; // Violation: IllegalType

    private final String array_[]; // Violation: ArrayTypeStyle

    public InputStyleTypes(
            final String path) {
        super(); // Violation: AvoidNoArgumentSuperConstructorCall
        path_ = path;
        map_ = null;
        array_ = null;
    }

    public String first() {
        return path_ + assigned_;
    }

    private static final String LATE = "foobar"; // Violation: DeclarationOrder

    public InputStyleTypes(
            final String path, // Violation above: ConstructorsDeclarationGrouping, DeclarationOrder
            final String other) {
        path_ = path + other;
        map_ = null;
        array_ = null;
    }

    public String overloaded(
            final String value) {
        return value;
    }

    public String other() {
        return path_;
    }

    public String overloaded(
            final int value) { // Violation above: OverloadMethodsDeclarationOrder
        return path_ + value;
    }

    static public String modifiers() { // Violation: ModifierOrder
        return LATE;
    }

    @Override // Violation: NoFinalizer
    protected void finalize() {
    }

    @Override // Violation: NoClone
    public Object clone() {
        return this;
    }

    @Override // Violation: EqualsHashCode
    public boolean equals(
            final Object other) {
        return false;
    }

    /**
     * Overrides without saying so.
     *
     * <p>{@inheritDoc}
     */
    public String toString() { // Violation: MissingOverride
        return path_;
    }

    private String helper() {
        return path_;
    }

    public String afterAPrivateMethod() { // Violation: PrivateMethodsLast
        return helper();
    }

    public static class NotFinal { // Violation: FinalOrAbstractClass

    }

    public static class PrivateConstructorOnly { // Violation: FinalClass, FinalOrAbstractClass

        private PrivateConstructorOnly() {
        }

    }

    public static final class MutableFoobarException extends Exception {

        private String message_; // Violation: MutableException

        public MutableFoobarException(
                final String message) {
            message_ = message;
        }

    }

    public interface Constants { // Violation: InterfaceIsType

        String FOOBAR = "foobar";

    }

    public interface Parameters {

        String foobar(
                String path); // Violation: FinalParametersWithoutBody

    }

    public enum Semicolon {
        FOO,
        BAR; // Violation: UnnecessarySemicolonInEnumeration
    }

    public static final class TrailingSemicolon {

        private final String foobar_;

        public TrailingSemicolon() {
            foobar_ = "foobar";
        }; // Violation: UnnecessarySemicolonAfterTypeMemberDeclaration, EmptyStatement, EmptyLineSeparator, RightCurly

    }

}; // Violation: UnnecessarySemicolonAfterOuterTypeDeclaration, EmptyStatement, EmptyLineSeparator, RightCurly
