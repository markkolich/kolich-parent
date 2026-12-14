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

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Set;

import static com.kolich.checkstyle.Statements.firstLine;
import static com.kolich.checkstyle.Statements.firstStatement;
import static com.kolich.checkstyle.Statements.hasEmptyLineBetween;
import static com.kolich.checkstyle.Statements.lastLine;
import static com.kolich.checkstyle.Statements.nextStatement;

/**
 * The preconditions that open a method or constructor are a paragraph of their own: an empty line
 * separates the last of them from the statement that follows.
 *
 * <pre>
 * checkNotNull(resource, "Resource cannot be null.");
 * checkNotNull(session, "Session cannot be null.");
 *
 * final String path = resource.getPath();
 * </pre>
 *
 * <p>A precondition is a statement that calls one of the configured {@code methods}, by default
 * Guava's {@code checkNotNull}, {@code checkArgument} and {@code checkState}, whether statically
 * imported or qualified. Only the preconditions at the start of a body count, after a
 * {@code super(...)} or {@code this(...)} call if there is one. A precondition used inside an
 * expression, such as {@code name_ = checkNotNull(name, "...")}, is a statement like any other.
 */
public final class PreconditionParagraphCheck extends AbstractCheck {

    /**
     * Message key for a statement that directly follows the opening preconditions.
     */
    public static final String MSG_KEY = "precondition.paragraph";

    private static final Set<String> DEFAULT_METHODS = Set.of("checkNotNull", "checkArgument", "checkState");

    private String[] lines_;

    private Set<String> methods_;

    public PreconditionParagraphCheck() {
        methods_ = DEFAULT_METHODS;
    }

    /**
     * Sets the names of the methods whose calls are preconditions.
     */
    public void setMethods(
            final String... methods) {
        methods_ = Set.copyOf(Arrays.asList(methods));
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
        return new int[] {TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF, TokenTypes.COMPACT_CTOR_DEF};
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
            return;
        }

        final DetailAST lastPrecondition = lastOpeningPrecondition(body);
        if (lastPrecondition == null) {
            return;
        }

        final DetailAST next = nextStatement(lastPrecondition);
        if (next != null && !hasEmptyLineBetween(lines_, lastLine(lastPrecondition), firstLine(next))) {
            log(firstLine(next), MSG_KEY);
        }
    }

    /**
     * The last of the preconditions that open the given body, or null if it opens with none.
     */
    @Nullable
    private DetailAST lastOpeningPrecondition(
            final DetailAST body) {
        DetailAST statement = firstStatement(body);
        if (statement != null && isConstructorCall(statement)) {
            statement = nextStatement(statement);
        }

        DetailAST last = null;
        while (statement != null && isPrecondition(statement)) {
            last = statement;
            statement = nextStatement(statement);
        }

        return last;
    }

    private boolean isPrecondition(
            final DetailAST statement) {
        if (statement.getType() != TokenTypes.EXPR) {
            return false;
        }

        final DetailAST call = statement.getFirstChild();
        if (call.getType() != TokenTypes.METHOD_CALL) {
            return false;
        }

        // An unqualified call names its method directly; a qualified one ends with it.
        final DetailAST name = call.getFirstChild();
        final DetailAST method = name.getType() == TokenTypes.DOT ? name.getLastChild() : name;

        return method.getType() == TokenTypes.IDENT && methods_.contains(method.getText());
    }

    private static boolean isConstructorCall(
            final DetailAST statement) {
        return statement.getType() == TokenTypes.SUPER_CTOR_CALL
                || statement.getType() == TokenTypes.CTOR_CALL;
    }

}
