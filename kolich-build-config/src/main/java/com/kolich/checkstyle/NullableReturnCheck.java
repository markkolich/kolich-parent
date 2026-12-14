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
import java.util.Set;

/**
 * A method that can return null says so: it is annotated {@code @Nullable} (or
 * {@code @CheckForNull}), from any package.
 *
 * <p>A method can return null when one of its return statements returns the null literal, or a
 * conditional expression with null as one of its results. Returns inside a lambda or an
 * anonymous class belong to another method, and are left to it.
 *
 * <p>Only the method that returns null is checked. The interface or superclass method it
 * implements is not visible to this check, and needs the same annotation by hand.
 */
public final class NullableReturnCheck extends AbstractCheck {

    /**
     * Message key for a method that returns null without being annotated as nullable.
     */
    public static final String MSG_KEY = "nullable.return";

    private static final Set<String> NULLABLE_ANNOTATIONS = Set.of("Nullable", "CheckForNull");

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
    public void visitToken(
            final DetailAST ast) {
        final DetailAST body = ast.findFirstToken(TokenTypes.SLIST);
        if (body == null || isAnnotatedNullable(ast)) {
            return;
        }

        final DetailAST returnOfNull = findReturnOfNull(body);
        if (returnOfNull != null) {
            log(ast.findFirstToken(TokenTypes.IDENT), MSG_KEY, returnOfNull.getLineNo());
        }
    }

    /**
     * The first return statement under the given node that can return null, or null if there is
     * none. Lambdas and the bodies of anonymous and local classes are not searched.
     */
    @Nullable
    private static DetailAST findReturnOfNull(
            final DetailAST ast) {
        for (DetailAST child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getType() == TokenTypes.LAMBDA || child.getType() == TokenTypes.OBJBLOCK) {
                continue;
            } else if (child.getType() == TokenTypes.LITERAL_RETURN && returnsNull(child)) {
                return child;
            }

            final DetailAST nested = findReturnOfNull(child);
            if (nested != null) {
                return nested;
            }
        }

        return null;
    }

    private static boolean returnsNull(
            final DetailAST returnStatement) {
        final DetailAST expression = returnStatement.findFirstToken(TokenTypes.EXPR);

        return expression != null && canBeNull(expression.getFirstChild());
    }

    /**
     * Whether the given expression is the null literal, or a conditional expression with a result
     * that can be null.
     */
    private static boolean canBeNull(
            final DetailAST expression) {
        if (expression.getType() == TokenTypes.LITERAL_NULL) {
            return true;
        } else if (expression.getType() != TokenTypes.QUESTION) {
            return false;
        }

        // The children of a conditional are its condition, "?", the first result, ":" and the
        // second result.
        for (DetailAST child = expression.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child != expression.getFirstChild() && canBeNull(child)) {
                return true;
            }
        }

        return false;
    }

    private static boolean isAnnotatedNullable(
            final DetailAST method) {
        DetailAST modifier = method.findFirstToken(TokenTypes.MODIFIERS).getFirstChild();
        while (modifier != null) {
            if (modifier.getType() == TokenTypes.ANNOTATION
                    && NULLABLE_ANNOTATIONS.contains(simpleName(modifier))) {
                return true;
            }

            modifier = modifier.getNextSibling();
        }

        return false;
    }

    private static String simpleName(
            final DetailAST annotation) {
        final DetailAST name = annotation.findFirstToken(TokenTypes.IDENT);
        if (name != null) {
            return name.getText();
        }

        // A qualified name, such as javax.annotation.Nullable.
        return annotation.findFirstToken(TokenTypes.DOT).getLastChild().getText();
    }

}
