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

/**
 * The methods a class offers come first, and its private helpers after them: in the body of a
 * class, enum or record, no public, protected or package-private method follows a private one.
 *
 * <p>Fields, constructors and nested types are not affected; their order is checked elsewhere.
 * The body of an anonymous class is left alone.
 */
public final class PrivateMethodsLastCheck extends AbstractCheck {

    /**
     * Message key for a method that is not private but follows a private method.
     */
    public static final String MSG_KEY = "private.methods.last";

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
        return new int[] {TokenTypes.CLASS_DEF, TokenTypes.ENUM_DEF, TokenTypes.RECORD_DEF};
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        boolean afterPrivateMethod = false;
        for (DetailAST member = ast.findFirstToken(TokenTypes.OBJBLOCK).getFirstChild(); member != null;
                member = member.getNextSibling()) {
            if (member.getType() != TokenTypes.METHOD_DEF) {
                continue;
            }

            if (isPrivate(member)) {
                afterPrivateMethod = true;
            } else if (afterPrivateMethod) {
                log(member.findFirstToken(TokenTypes.IDENT), MSG_KEY);
            }
        }
    }

    private static boolean isPrivate(
            final DetailAST method) {
        return method.findFirstToken(TokenTypes.MODIFIERS)
                .findFirstToken(TokenTypes.LITERAL_PRIVATE) != null;
    }

}
