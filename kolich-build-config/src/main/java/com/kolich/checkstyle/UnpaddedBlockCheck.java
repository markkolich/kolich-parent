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

import static com.kolich.checkstyle.Statements.isEmptyLine;

/**
 * A block's body is not padded: no empty line directly after its opening brace, and none
 * directly before its closing brace.
 *
 * <p>This applies to every braced block (method, constructor and lambda bodies, and the blocks
 * of control statements) and to the body of an anonymous class. The body of a named type is left
 * alone, because it is padded instead.
 *
 * <p>A comment counts as content. An empty line between a block's last statement and a comment
 * that follows it is allowed; an empty line between that comment and the closing brace is not.
 */
public final class UnpaddedBlockCheck extends AbstractCheck {

    /**
     * Message key for an empty line directly after a block's opening brace.
     */
    public static final String MSG_AFTER_OPENING_BRACE = "unpadded.block.after.opening.brace";

    /**
     * Message key for an empty line directly before a block's closing brace.
     */
    public static final String MSG_BEFORE_CLOSING_BRACE = "unpadded.block.before.closing.brace";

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
        return new int[] {TokenTypes.SLIST, TokenTypes.OBJBLOCK};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        lines_ = getLines();
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        final DetailAST closingBrace = ast.getLastChild();
        if (closingBrace == null || closingBrace.getType() != TokenTypes.RCURLY) {
            // The statements of a switch case group, which have no braces of their own.
            return;
        } else if (ast.getType() == TokenTypes.OBJBLOCK
                && ast.getParent().getType() != TokenTypes.LITERAL_NEW) {
            // The body of a named type, which is padded rather than not.
            return;
        }

        final int openingLine = openingBrace(ast).getLineNo();
        final int closingLine = closingBrace.getLineNo();
        if (openingLine == closingLine) {
            // A block written on one line has no edges to pad.
            return;
        }

        if (isEmptyLine(lines_, openingLine + 1)) {
            log(openingLine + 1, MSG_AFTER_OPENING_BRACE);
        }

        // An empty block holding nothing but one empty line was reported just above.
        if (closingLine - 1 > openingLine + 1 && isEmptyLine(lines_, closingLine - 1)) {
            log(closingLine - 1, MSG_BEFORE_CLOSING_BRACE);
        }
    }

    private static DetailAST openingBrace(
            final DetailAST block) {
        if (block.getType() == TokenTypes.OBJBLOCK) {
            return block.findFirstToken(TokenTypes.LCURLY);
        }

        // A statement block's own node is its opening brace.
        return block;
    }

}
