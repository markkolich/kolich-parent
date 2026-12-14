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

package com.kolich.checkstyle;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import static com.kolich.checkstyle.Statements.isStatement;
import static com.kolich.checkstyle.Statements.startsParagraph;

/**
 * The return that ends a method shares its paragraph with at most one other statement. A method
 * ends either with its return standing alone, or with a value declared and then returned:
 *
 * <pre>
 * final Path cachedResource = generateCachedResourcePath(resourcePath);
 * return Files.exists(cachedResource);
 * </pre>
 *
 * <p>The limit is {@code max} statements, the return included. Only the last statement of a
 * method body is checked; an early return from a guard clause, and a return at the end of a
 * nested block, are left alone.
 */
public final class ReturnParagraphCheck extends AbstractCheck {

    /**
     * Message key for a final return that ends a paragraph longer than the maximum.
     */
    public static final String MSG_KEY = "return.paragraph";

    private static final int DEFAULT_MAX = 2;

    private String[] lines_;

    private int max_;

    public ReturnParagraphCheck() {
        max_ = DEFAULT_MAX;
    }

    /**
     * Sets the most statements the paragraph that ends with a method's final return may hold,
     * the return included.
     */
    public void setMax(
            final int max) {
        max_ = max;
    }

    @Override
    public int[] getDefaultTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getAcceptableTokens() {
        return getRequiredTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return new int[] {TokenTypes.METHOD_DEF};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        lines_ = getLines();
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        final DetailAST body = ast.findFirstToken(TokenTypes.SLIST);
        if (body == null) {
            // An abstract or interface method.
            return;
        }

        DetailAST previous = null;
        int length = 0;
        for (DetailAST child = body.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (!isStatement(child)) {
                continue;
            }

            if (startsParagraph(lines_, previous, child)) {
                length = 1;
            } else {
                length++;
            }

            previous = child;
        }

        if (previous != null && previous.getType() == TokenTypes.LITERAL_RETURN && length > max_) {
            log(previous, MSG_KEY, max_);
        }
    }

}
