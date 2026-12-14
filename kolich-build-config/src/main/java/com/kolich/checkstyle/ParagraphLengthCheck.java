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

import static com.kolich.checkstyle.Statements.firstLine;
import static com.kolich.checkstyle.Statements.isStatement;
import static com.kolich.checkstyle.Statements.startsParagraph;

/**
 * Paragraphs inside a block are short: each one takes no more than {@code max} steps, where a run
 * of statements of the same kind is one step. A constructor that assigns ten fields, or a column
 * of assertions, is one step however long it is; a declaration, a call, another declaration and
 * an {@code if} are four.
 *
 * <p>Statements are of the same kind when they are all local variable declarations, all
 * assignments, all unqualified calls (such as statically imported preconditions or assertions),
 * or all calls on the same receiver ({@code sb.append(...)}, {@code LOG.warn(...)}). Every other
 * statement, such as an {@code if}, a loop or a {@code return}, is a step of its own.
 *
 * <p>A statement that spans several lines counts once, and a compound statement counts once in
 * the block that holds it; its own body is a block of its own. A comment between two statements
 * does not end a paragraph, only an empty line does.
 */
public final class ParagraphLengthCheck extends AbstractCheck {

    /**
     * Message key for a statement that makes its paragraph longer than the maximum.
     */
    public static final String MSG_KEY = "paragraph.length";

    private static final int DEFAULT_MAX = 5;

    private static final String DECLARATION = "declaration";
    private static final String ASSIGNMENT = "assignment";
    private static final String UNQUALIFIED_CALL = "unqualified call";
    private static final String CALL_ON = "call on ";

    private static final Set<Integer> ASSIGNMENT_TYPES = Set.of(TokenTypes.ASSIGN,
            TokenTypes.PLUS_ASSIGN, TokenTypes.MINUS_ASSIGN, TokenTypes.STAR_ASSIGN,
            TokenTypes.DIV_ASSIGN, TokenTypes.MOD_ASSIGN, TokenTypes.SL_ASSIGN, TokenTypes.SR_ASSIGN,
            TokenTypes.BSR_ASSIGN, TokenTypes.BAND_ASSIGN, TokenTypes.BOR_ASSIGN, TokenTypes.BXOR_ASSIGN);

    private String[] lines_;

    private int max_;

    public ParagraphLengthCheck() {
        max_ = DEFAULT_MAX;
    }

    /**
     * Sets the most steps a paragraph may take.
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
        return new int[] {TokenTypes.SLIST};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        lines_ = getLines();
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        DetailAST previous = null;
        String previousKind = null;
        int steps = 0;
        for (DetailAST child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (!isStatement(child)) {
                continue;
            }

            final String kind = kindOf(child);
            if (startsParagraph(lines_, previous, child)) {
                steps = 1;
            } else if (kind == null || !kind.equals(previousKind)) {
                steps++;

                // Reported once per paragraph, at the first step over the limit.
                if (steps == max_ + 1) {
                    log(firstLine(child), MSG_KEY, max_);
                }
            }

            previous = child;
            previousKind = kind;
        }
    }

    /**
     * The kind of the given statement, or null for a statement that is a step of its own.
     */
    @Nullable
    private static String kindOf(
            final DetailAST statement) {
        if (statement.getType() == TokenTypes.VARIABLE_DEF) {
            return DECLARATION;
        } else if (statement.getType() != TokenTypes.EXPR) {
            return null;
        }

        final DetailAST expression = statement.getFirstChild();
        if (isAssignment(expression)) {
            return ASSIGNMENT;
        } else if (expression.getType() != TokenTypes.METHOD_CALL) {
            return null;
        }

        return kindOfCall(expression);
    }

    @Nullable
    private static String kindOfCall(
            final DetailAST call) {
        // Walk to the start of the chain: the receiver of its first call.
        DetailAST head = call;
        while (head.getType() == TokenTypes.METHOD_CALL || head.getType() == TokenTypes.DOT) {
            if (head.getType() == TokenTypes.METHOD_CALL && head.getFirstChild().getType() != TokenTypes.DOT) {
                return UNQUALIFIED_CALL;
            }

            head = head.getFirstChild();
        }

        if (head.getType() == TokenTypes.IDENT
                || head.getType() == TokenTypes.LITERAL_THIS
                || head.getType() == TokenTypes.LITERAL_SUPER) {
            return CALL_ON + head.getText();
        }

        // A chain that starts from anything else, such as "new Foobar()".
        return null;
    }

    private static boolean isAssignment(
            final DetailAST expression) {
        return ASSIGNMENT_TYPES.contains(expression.getType());
    }

}
