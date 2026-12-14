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

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import javax.annotation.Nullable;

/**
 * Line arithmetic over the syntax tree, shared by the checks in this package.
 *
 * <p>A node's own line is not always where its code starts or ends: a method call is placed at
 * its opening parenthesis, after its receiver, and the semicolon that ends a statement is the
 * statement's sibling rather than its child. These helpers look at the whole subtree instead.
 */
public final class Statements {

    // Cannot instantiate
    private Statements() {
    }

    /**
     * Whether the given child of a block is a statement, rather than the semicolon that ends one
     * or the block's closing brace.
     */
    public static boolean isStatement(
            final DetailAST ast) {
        final int type = ast.getType();

        return type != TokenTypes.SEMI && type != TokenTypes.RCURLY;
    }

    /**
     * The first statement of the given block, or null for an empty block.
     */
    @Nullable
    public static DetailAST firstStatement(
            final DetailAST block) {
        DetailAST child = block.getFirstChild();
        while (child != null && !isStatement(child)) {
            child = child.getNextSibling();
        }

        return child;
    }

    /**
     * The statement after the given one in the same block, or null for the last statement.
     */
    @Nullable
    public static DetailAST nextStatement(
            final DetailAST statement) {
        DetailAST next = statement.getNextSibling();
        while (next != null && !isStatement(next)) {
            next = next.getNextSibling();
        }

        return next;
    }

    /**
     * The first line of the given node's subtree.
     */
    public static int firstLine(
            final DetailAST ast) {
        int first = ast.getLineNo();
        for (DetailAST child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
            first = Math.min(first, firstLine(child));
        }

        return first;
    }

    /**
     * The last line of a statement: the last line of its subtree, or of the semicolon that
     * follows it.
     */
    public static int lastLine(
            final DetailAST ast) {
        int last = ast.getLineNo();
        for (DetailAST child = ast.getFirstChild(); child != null; child = child.getNextSibling()) {
            last = Math.max(last, lastLine(child));
        }

        final DetailAST next = ast.getNextSibling();
        if (next != null && next.getType() == TokenTypes.SEMI) {
            last = Math.max(last, next.getLineNo());
        }

        return last;
    }

    /**
     * Whether the given statement starts a paragraph: it is the first statement of its block, or
     * an empty line separates it from the statement before it.
     */
    public static boolean startsParagraph(
            final String[] lines,
            @Nullable final DetailAST previous,
            final DetailAST statement) {
        return previous == null || hasEmptyLineBetween(lines, lastLine(previous), firstLine(statement));
    }

    /**
     * Whether the given 1-based line is empty or holds only whitespace. A line outside the file
     * is not empty.
     */
    public static boolean isEmptyLine(
            final String[] lines,
            final int line) {
        return line >= 1 && line <= lines.length && lines[line - 1].isBlank();
    }

    /**
     * Whether any line strictly between the two given 1-based lines is empty.
     */
    public static boolean hasEmptyLineBetween(
            final String[] lines,
            final int afterLine,
            final int beforeLine) {
        for (int line = afterLine + 1; line < beforeLine; line++) {
            if (isEmptyLine(lines, line)) {
                return true;
            }
        }

        return false;
    }

}
