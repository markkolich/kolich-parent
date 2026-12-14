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

import java.util.regex.Pattern;

/**
 * A block is followed by an empty line. When a line holds nothing but a closing brace, the line
 * after it is empty, holds another closing brace, or starts a {@code case} or {@code default}
 * label of the switch the brace sits in. A line that starts with a dot is allowed too: it
 * continues a chain of calls the block is part of, such as {@code }).join();} split across lines.
 *
 * <p>Only real closing braces count. A brace inside a string or a text block, such as the end of
 * a JSON document in a test, is not a block's, and is left alone.
 */
public final class EmptyLineAfterBlockCheck extends AbstractCheck {

    /**
     * Message key for a closing brace that the next statement follows directly.
     */
    public static final String MSG_KEY = "empty.line.after.block";

    private static final Pattern ALLOWED_NEXT_LINE = Pattern.compile("^(\\}|\\.|case\\b|default\\b)");

    private static final String CLOSING_BRACE = "}";

    private String[] lines_;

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
        return new int[] {TokenTypes.RCURLY};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        lines_ = getLines();
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        final int line = ast.getLineNo();
        if (line >= lines_.length || !CLOSING_BRACE.equals(lines_[line - 1].strip())) {
            // The last line of the file, or a brace that shares its line with something else.
            return;
        }

        final String next = lines_[line].strip();
        if (!next.isEmpty() && !ALLOWED_NEXT_LINE.matcher(next).lookingAt()) {
            log(line, MSG_KEY);
        }
    }

}
