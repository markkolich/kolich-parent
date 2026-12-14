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
 * A comment on a line of its own starts with a capital letter, the way a sentence does. Only the
 * first line of a run of line comments is checked; the lines after it continue the same
 * sentence.
 *
 * <p>A comment whose first word is anything other than a plain lowercase word is left alone, so
 * an identifier such as {@code timeRangeUpperBound} or {@code initialize()}, a URL, or
 * commented-out code keeps its own case. A comment that follows code on the same line is left
 * alone too.
 */
public final class CommentCapitalCheck extends AbstractCheck {

    /**
     * Message key for a comment that starts with a lowercase word.
     */
    public static final String MSG_KEY = "comment.capital";

    private static final Pattern PLAIN_LOWERCASE_WORD = Pattern.compile("^[a-z]+[,.;:!?]?$");

    private static final String SLASHES = "//";

    private String[] lines_;

    @Override
    public boolean isCommentNodesRequired() {
        return true;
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
        return new int[] {TokenTypes.SINGLE_LINE_COMMENT};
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
        final String text = lines_[line - 1];
        if (!text.substring(0, ast.getColumnNo()).isBlank()) {
            // A comment that follows code on the same line.
            return;
        } else if (line > 1 && lines_[line - 2].strip().startsWith(SLASHES)) {
            // A line that continues the comment above it.
            return;
        }

        final String content = text.substring(ast.getColumnNo() + SLASHES.length()).strip();
        final int space = content.indexOf(' ');
        final String firstWord = space < 0 ? content : content.substring(0, space);
        if (PLAIN_LOWERCASE_WORD.matcher(firstWord).matches()) {
            log(ast, MSG_KEY);
        }
    }

}
