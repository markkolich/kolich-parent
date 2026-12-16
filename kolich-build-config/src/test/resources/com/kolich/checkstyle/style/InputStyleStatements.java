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

import com.google.common.collect.ImmutableList;

import javax.annotation.Nullable;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Statements and expressions. Every line marked "Violation" must be reported by the rules it names,
 * and by no others.
 */
public final class InputStyleStatements {

    private static final String FOOBAR = "foobar";

    private final String path_;

    public InputStyleStatements(
            final String path) {
        path_ = path;
    }

    public String notFinal(
            String value) { // Violation: FinalParameters, FinalLocalVariable
        return value;
    }

    public String locals() {
        String local = path_; // Violation: FinalLocalVariable
        var inferred = path_; // Violation: NoVar, FinalLocalVariable

        return local + inferred;
    }

    public String qualified() {
        return this.path_; // Violation: NoThisQualifier
    }

    public List<String> collections() {
        final List<String> list = new ArrayList<>(); // Violation: IllegalInstantiation
        final List<String> collected = list.stream()
                .collect(Collectors.toList()); // Violation: GuavaImmutableCollectors

        return ImmutableList.copyOf(collected);
    }

    public boolean comparisons(
            final String value) {
        final boolean constantRight = value.equals(FOOBAR); // Violation: ConstantOnTheLeftOfEquals
        final boolean literalRight = value.equals("foobar"); // Violation: EqualsAvoidNull
        final boolean nullLeft = null == value; // Violation: NullOnTheRight
        final boolean identity = value == "foobar"; // Violation: StringLiteralEquality
        final boolean simplify = constantRight == true; // Violation: SimplifyBooleanExpression

        return literalRight || nullLeft || identity || simplify;
    }

    public boolean chains(
            final String value) {
        return value.contains(value.trim().strip()); // Violation: ChainedCallArgument
    }

    public boolean simplifyReturn(
            final boolean flag) {
        if (flag) { // Violation: SimplifyBooleanReturn
            return true;
        } else {
            return false;
        }
    }

    public String assignments(
            final String value) {
        String inner; // Violation: FinalLocalVariable
        final String outer = inner = value; // Violation: InnerAssignment

        return outer + inner;
    }

    public String reassigned(
            String value) { // Violation: FinalParameters
        value = FOOBAR; // Violation: ParameterAssignment

        return value;
    }

    public String hidden(
            final String path_) { // Violation: HiddenField, ParameterName
        return path_;
    }

    public String unused() {
        final String unused = FOOBAR; // Violation: UnusedLocalVariable

        return path_;
    }

    public int loops(
            final int count) {
        int total = 0;
        for (int i = 0; i < count; i++) {
            i++; // Violation: ModifiedControlVariable
            total += i;
        }

        return total;
    }

    public int declarations() {
        final int first = 1, second = 2; // Violation: MultipleVariableDeclarations

        return first + second;
    }

    public int switches(
            final int value) {
        int result = 0;
        switch (value) { // Violation: MissingSwitchDefault
            case 1:
                result = 1;
            case 2: // Violation: FallThrough
                result = 2;
                break;
        }

        return result;
    }

    public int defaultFirst(
            final int value) {
        switch (value) {
            default: // Violation: DefaultComesLast
                return 0;
            case 1:
                return 1;
        }
    }

    public long literals() {
        final long lower = 10l; // Violation: UpperEll
        final String octal = "\042"; // Violation: IllegalTokenText
        // Violation below: AvoidEscapedUnicodeCharacters
        final String escaped = "\u00e9";

        return lower + octal.length() + escaped.length();
    }

    public String conditionals(
            final boolean first,
            final boolean second) {
        return first ? (second ? FOOBAR : path_) : path_; // Violation: NoNestedTernary
    }

    public List<String> lambdas(
            final List<String> values) {
        return values.stream()
                .map((v) -> v + FOOBAR) // Violation: UnnecessaryParentheses
                .collect(ImmutableList.toImmutableList());
    }

    public List<String> doubleBrace() {
        return new ImmutableList.Builder<String>() {{ // Violation: AvoidDoubleBraceInitialization
                add(FOOBAR);
            }}.build(); // Violation: RightCurly
    }

    public String distance() {
        String declared = FOOBAR; // Violation: VariableDeclarationUsageDistance
        foo();
        bar();
        baz();
        qux();
        declared += path_;

        return declared;
    }

    public String throwsTwo() throws Exception, Error { // Violation: IllegalThrows, ThrowsCount
        return path_;
    }

    public String resources() throws Exception {
        // Violation below: UnnecessarySemicolonInTryWithResources
        try (final StringReader reader = new StringReader(path_);) {
            return String.valueOf(reader.read());
        }
    }

    public String swallowed() {
        try {
            return path_;
        } catch (final Exception e) {
        } // Violation above: EmptyCatchBlock

        return FOOBAR;
    }

    public String returnParagraph() {
        final String first = path_;
        final String second = first + FOOBAR;
        final String third = second + FOOBAR;
        LOG.debug("Foobar: {}", third);
        return third; // Violation: ReturnParagraph
    }

    public void paragraph() {
        foo();
        final String first = path_;
        bar(first);
        final String second = first;
        baz(second);
        final String third = second; // Violation: ParagraphLength
        qux(third);
    }

    public String chained() {
        return ImmutableList.of(path_).stream()
                .map(v -> v + FOOBAR).findFirst() // Violation: ChainedCallWrap
                .orElse(FOOBAR);
    }

    public String nullable() { // Violation: NullableReturn
        return null;
    }

    @Nullable
    public String labelled() {
        return null;
    }

}
