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

/**
 * Size and complexity ceilings. Every line marked "Violation" must be reported by the rules it
 * names, and by no others.
 */
public final class InputStyleSize {

    private static final Runnable LONG_ANONYMOUS_CLASS = new Runnable() { // Violation: AnonInnerLength
            @Override
            public void run() {
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
                foo();
            }
        };

    private final int count_;

    public InputStyleSize(
            final int count) {
        count_ = count;
    }

    public InputStyleSize(
            final int c0, // Violation above: ConstructorParameterNumber
            final int c1,
            final int c2,
            final int c3,
            final int c4,
            final int c5,
            final int c6,
            final int c7,
            final int c8,
            final int c9,
            final int c10,
            final int c11,
            final int c12) {
        count_ = c0;
    }

    public int nesting(
            final boolean flag) {
        if (flag) {
            if (count_ > 0) {
                if (count_ > 1) {
                    if (count_ > 2) { // Violation: NestedIfDepth
                        return 1;
                    }
                }
            }
        }

        return 0;
    }

    public int tries() {
        try {
            try {
                try { // Violation: NestedTryDepth
                    return foo();
                } catch (final Exception e) {
                    return 1;
                }
            } catch (final Exception e) {
                return 2;
            }
        } catch (final Exception e) {
            return 3;
        }
    }

    public int loops() {
        int total = 0;
        for (int i = 0; i < count_; i++) {
            for (int j = 0; j < count_; j++) {
                for (int k = 0; k < count_; k++) { // Violation: NestedForDepth
                    total++;
                }
            }
        }

        return total;
    }

    public boolean booleans(
            final boolean a1,
            final boolean a2,
            final boolean a3,
            final boolean a4,
            final boolean a5) {
        return a1 && a2 || a3 && a4 || a5; // Violation: BooleanExpressionComplexity
    }

    public int complexity(
            final int value) { // Violation above: CyclomaticComplexity
        if (value == 0) {
            return 0;
        }

        if (value == 1) {
            return 1;
        }

        if (value == 2) {
            return 2;
        }

        if (value == 3) {
            return 3;
        }

        if (value == 4) {
            return 4;
        }

        if (value == 5) {
            return 5;
        }

        if (value == 6) {
            return 6;
        }

        if (value == 7) {
            return 7;
        }

        if (value == 8) {
            return 8;
        }

        if (value == 9) {
            return 9;
        }

        if (value == 10) {
            return 10;
        }

        if (value == 11) {
            return 11;
        }

        if (value == 12) {
            return 12;
        }

        if (value == 13) {
            return 13;
        }

        if (value == 14) {
            return 14;
        }

        if (value == 15) {
            return 15;
        }

        return -1;
    }

    public int parameters(
            final int p0, // Violation above: ParameterNumber
            final int p1,
            final int p2,
            final int p3,
            final int p4,
            final int p5,
            final int p6,
            final int p7,
            final int p8) {
        return p0;
    }

    public void longMethod() { // Violation: MethodLength
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
        foo();
    }

}
