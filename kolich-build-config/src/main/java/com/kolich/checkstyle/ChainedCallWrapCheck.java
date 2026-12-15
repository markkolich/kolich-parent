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
 * Once a chain of method calls is broken across lines, every call after the first starts a line
 * of its own, with its dot leading. For example:
 *
 * <pre>
 * return foobars.stream()
 *         .filter(f -&gt; f.isVisible())
 *         .collect(ImmutableList.toImmutableList());
 * </pre>
 *
 * <p>Calls on the line where the chain starts are left alone, so a chain may open with
 * {@code credentialFile.getCredentials().stream()}; it is from the first dot that starts a line
 * onwards that every call needs a line of its own. A chain that wraps only inside an argument
 * list is not broken, and the calls inside an argument form a chain of their own.
 *
 * <p>A call may follow the closing brace of a lambda or anonymous class it is chained to, as in
 * {@code }).join()}: the brace ends the line before it, so the call is as good as on a line of its
 * own. A call after that one needs a line of its own again.
 */
public final class ChainedCallWrapCheck extends AbstractCheck {

    /**
     * Message key for a call that shares its line with the call before it in a broken chain.
     */
    public static final String MSG_KEY = "chained.call.wrap";

    // What may come before a dot that follows a block: its closing brace, and closing parentheses.
    private static final Pattern AFTER_A_BLOCK = Pattern.compile("\\s*}[)}]*");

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
        return new int[] {TokenTypes.METHOD_CALL};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        lines_ = getLines();
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        if (isInnerLink(ast)) {
            // Checked with the rest of its chain, from the outermost call.
            return;
        }

        for (DetailAST link = ast; isQualifiedCall(link); link = receiver(link)) {
            final DetailAST dot = link.getFirstChild();
            if (!startsLine(dot) && !followsABlock(dot) && isBrokenBefore(link)) {
                log(dot, MSG_KEY);
            }
        }
    }

    /**
     * Whether a dot earlier in the given call's chain starts a line.
     */
    private boolean isBrokenBefore(
            final DetailAST call) {
        for (DetailAST link = receiver(call); isQualifiedCall(link); link = receiver(link)) {
            if (startsLine(link.getFirstChild())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Whether the given token starts its line, with only whitespace before it.
     */
    private boolean startsLine(
            final DetailAST token) {
        final String line = lines_[token.getLineNo() - 1];

        return line.substring(0, Math.min(token.getColumnNo(), line.length())).isBlank();
    }

    /**
     * Whether the given token comes right after the closing brace of a block, with only closing
     * parentheses between them and nothing before the brace on its line.
     */
    private boolean followsABlock(
            final DetailAST token) {
        final String line = lines_[token.getLineNo() - 1];

        return AFTER_A_BLOCK.matcher(line.substring(0, Math.min(token.getColumnNo(), line.length()))).matches();
    }

    /**
     * Whether the given call is the receiver of another call, such as {@code b()} in
     * {@code a.b().c()}.
     */
    private static boolean isInnerLink(
            final DetailAST call) {
        final DetailAST parent = call.getParent();

        return parent.getType() == TokenTypes.DOT
                && parent.getFirstChild() == call
                && parent.getParent().getType() == TokenTypes.METHOD_CALL;
    }

    /**
     * Whether the given node is a call made on a receiver, such as {@code a.b()}, rather than an
     * unqualified call such as {@code b()} or anything else.
     */
    private static boolean isQualifiedCall(
            final DetailAST ast) {
        return ast.getType() == TokenTypes.METHOD_CALL
                && ast.getFirstChild().getType() == TokenTypes.DOT;
    }

    private static DetailAST receiver(
            final DetailAST call) {
        return call.getFirstChild().getFirstChild();
    }

}
