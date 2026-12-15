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

import java.util.List;
import java.util.Map;

/**
 * Whitespace, braces, indentation and wrapping. Every line marked "Violation" must be reported by
 * the rules it names, and by no others.
 */
public final class InputStyleLayout {

    private static final String TABBED = "foo	bar"; // Violation: FileTabCharacter

    private final int count_;
    public InputStyleLayout(
            final int count) { // Violation above: EmptyLineSeparator
        count_ = count;
    }

    public int braces(
            final boolean flag) {
        if (flag) return count_; // Violation: NeedBraces

        if (flag)
        { // Violation: LeftCurly
            return 1;
        }

        if (flag) {
            return 2; } // Violation: RightCurly

        return 0;
    }

    public int whitespace(
            final int value) {
        final int sum = value+1; // Violation: WhitespaceAround, WhitespaceAround
        final int[] values = {value,sum}; // Violation: WhitespaceAfter
        final int product = (int)sum; // Violation: WhitespaceAfter
        final int padded = foo ( value); // Violation: MethodParamPad, ParenPad
        final int spaced = foo(value) ; // Violation: NoWhitespaceBefore
        final int cast = ( int) padded; // Violation: TypecastParenPad
        final List< String> generic = ImmutableList.of(); // Violation: GenericWhitespace
        final int twice = value *  2; // Violation: SingleSpaceSeparator

        return sum + values.length + product + spaced + cast + generic.size() + twice;
    }

    public int statements(
            final int value) {
        final int one = value; final int two = value; // Violation: OneStatementPerLine, MultipleVariableDeclarations
        ; // Violation: EmptyStatement
        for (int i = 0; i < value; ) { // Violation: EmptyForIteratorPad
            return one;
        }

        return two;
    }

    public void emptyBlock(
            final boolean flag) {
        // Violation below: EmptyBlock
        if (flag) {
        }
    }

    public int indentation(
            final int value) {
          final int wrong = value; // Violation: Indentation
        return wrong;
    }

    public String trailing() {
        return "foobar"; 
    } // Violation above: Regexp

    public int wrapping(
            final int first,
            final int second) {
        final int sum = first +
                second; // Violation above: OperatorWrap
        final int assigned
                = first; // Violation: AssignmentWrap
        final int chosen = first > second ?
                first : second; // Violation above: ConditionalWrap
        final String chained = ImmutableList.of(first).
                toString(); // Violation above: SeparatorWrap
        final Map<String, Integer> map = ImmutableMap.of("foobar"
                , first); // Violation: SeparatorWrap

        return sum + assigned + chosen + chained.length() + map.size();
    }

    public int commentIndentation(
            final int value) {
            // Violation below: CommentsIndentation
            // A comment indented further than the code below it.
        return value;
    }

    public String lineLength() {
        return "foobar"; // Comment past the column limit: foobar foobar foobar foobar foobar foobar foobar foobar foobar foobar.
    } // Violation above: LineLength

    public int blocks(
            final boolean flag) {

        if (flag) { // Violation above: UnpaddedBlock
            return 1;
        }
        final int value = count_; // Violation above: EmptyLineAfterBlock

        return value;
    }

    public int separator() {
        return count_;
    } // Violation above: RegexpMultiline


    public int twoEmptyLines() {
        return count_;
    }

}
