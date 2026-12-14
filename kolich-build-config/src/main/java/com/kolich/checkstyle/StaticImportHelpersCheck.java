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
import com.puppycrawl.tools.checkstyle.api.FullIdent;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * A helper from one of the application's own helper classes is called through a static import,
 * never through its class name: {@code normalizePath(username, path)}, not
 * {@code PathUtils.normalizePath(username, path)}.
 *
 * <p>A helper class is one whose name matches {@code classNamePattern}, by default a name ending
 * in {@code Utils} or {@code Util}. It belongs to the application when it is imported from a
 * package under the same root package as the file being checked, or when it is not imported at
 * all, which makes it a class in the file's own package. That second inference is skipped in a
 * file with a wildcard import from outside the application, which could be where it came from.
 *
 * <p>Helpers from other libraries, such as Apache Commons' {@code StringUtils}, stay qualified,
 * and so does every class that is not a helper class, such as a builder or a factory. The check
 * sees one file and no types, so a static helper on a class with any other name is not
 * recognised. Method references and constants are left alone; only calls are checked.
 */
public final class StaticImportHelpersCheck extends AbstractCheck {

    /**
     * Message key for a call to an application helper through its class name.
     */
    public static final String MSG_KEY = "static.import.helpers";

    private static final Pattern DEFAULT_CLASS_NAME_PATTERN = Pattern.compile("^.+Utils?$");

    private static final Set<Integer> TYPE_DEFINITIONS = Set.of(TokenTypes.CLASS_DEF,
            TokenTypes.INTERFACE_DEF, TokenTypes.ENUM_DEF, TokenTypes.RECORD_DEF,
            TokenTypes.ANNOTATION_DEF);

    private Pattern classNamePattern_;

    // What the file being checked imports and declares, worked out at the start of each file.
    private Set<String> ownHelpers_;
    private Set<String> importedNames_;
    private Set<String> declaredTypes_;
    private boolean inferSamePackage_;

    public StaticImportHelpersCheck() {
        classNamePattern_ = DEFAULT_CLASS_NAME_PATTERN;
        ownHelpers_ = Set.of();
        importedNames_ = Set.of();
        declaredTypes_ = Set.of();
        inferSamePackage_ = false;
    }

    /**
     * Sets the pattern a class name matches when the class holds helpers.
     */
    public void setClassNamePattern(
            final Pattern classNamePattern) {
        classNamePattern_ = classNamePattern;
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
        return new int[] {TokenTypes.METHOD_CALL};
    }

    @Override
    public void beginTree(
            final DetailAST rootAst) {
        final String rootPackage = rootPackageOf(rootAst);
        if (rootPackage == null) {
            // A file in the default package has no application to belong to.
            ownHelpers_ = Set.of();
            importedNames_ = Set.of();
            declaredTypes_ = Set.of();
            inferSamePackage_ = false;
            return;
        }

        ownHelpers_ = toSet(explicitImports(rootAst)
                .filter(name -> isUnder(name, rootPackage) && isHelperClass(simpleName(name)))
                .map(StaticImportHelpersCheck::simpleName));
        importedNames_ = toSet(explicitImports(rootAst)
                .map(StaticImportHelpersCheck::simpleName));
        declaredTypes_ = toSet(topLevelNodes(rootAst)
                .filter(node -> TYPE_DEFINITIONS.contains(node.getType()))
                .map(node -> node.findFirstToken(TokenTypes.IDENT).getText()));
        inferSamePackage_ = topLevelNodes(rootAst)
                .filter(StaticImportHelpersCheck::isWildcardImport)
                .noneMatch(node -> !isUnder(importedName(node), rootPackage));
    }

    @Override
    public void visitToken(
            final DetailAST ast) {
        final DetailAST dot = ast.getFirstChild();
        if (dot.getType() != TokenTypes.DOT || dot.getFirstChild().getType() != TokenTypes.IDENT) {
            return;
        }

        final String owner = dot.getFirstChild().getText();
        if (isOwnHelper(owner)) {
            log(dot, MSG_KEY, owner, dot.getLastChild().getText());
        }
    }

    private boolean isOwnHelper(
            final String name) {
        if (ownHelpers_.contains(name)) {
            return true;
        } else if (!inferSamePackage_ || importedNames_.contains(name) || declaredTypes_.contains(name)) {
            return false;
        }

        // Not imported, so a class in this file's own package, if it is a helper class at all.
        return isHelperClass(name);
    }

    private boolean isHelperClass(
            final String simpleName) {
        return classNamePattern_.matcher(simpleName).matches();
    }

    /**
     * The first segment of the file's package, or null for a file in the default package.
     */
    @Nullable
    private static String rootPackageOf(
            @Nullable final DetailAST rootAst) {
        final DetailAST packageDef = topLevelNodes(rootAst)
                .filter(node -> node.getType() == TokenTypes.PACKAGE_DEF)
                .findFirst()
                .orElse(null);
        if (packageDef == null) {
            return null;
        }

        // A package declaration holds its annotations, its name and a semicolon.
        final String name = FullIdent.createFullIdent(packageDef.getLastChild().getPreviousSibling()).getText();
        final int firstDot = name.indexOf('.');

        return firstDot < 0 ? name : name.substring(0, firstDot);
    }

    /**
     * The package declaration, imports and types at the top of the file. Depending on the
     * version of Checkstyle, the root of the tree is either the compilation unit holding them or
     * the first of them.
     */
    private static Stream<DetailAST> topLevelNodes(
            @Nullable final DetailAST rootAst) {
        if (rootAst == null) {
            return Stream.empty();
        }

        final DetailAST first = rootAst.getType() == TokenTypes.COMPILATION_UNIT
                ? rootAst.getFirstChild()
                : rootAst;

        return Stream.iterate(first, Objects::nonNull, DetailAST::getNextSibling);
    }

    private static Stream<String> explicitImports(
            @Nullable final DetailAST rootAst) {
        return topLevelNodes(rootAst)
                .filter(node -> node.getType() == TokenTypes.IMPORT && !isWildcardImport(node))
                .map(StaticImportHelpersCheck::importedName);
    }

    private static boolean isWildcardImport(
            final DetailAST node) {
        return node.getType() == TokenTypes.IMPORT
                && node.getFirstChild().getType() == TokenTypes.DOT
                && node.getFirstChild().getLastChild().getType() == TokenTypes.STAR;
    }

    /**
     * The name an import names, without the trailing ".*" of a wildcard import.
     */
    private static String importedName(
            final DetailAST importNode) {
        final DetailAST name = importNode.getFirstChild();
        if (isWildcardImport(importNode)) {
            return FullIdent.createFullIdent(name.getFirstChild()).getText();
        }

        return FullIdent.createFullIdent(name).getText();
    }

    private static boolean isUnder(
            final String name,
            final String rootPackage) {
        return name.startsWith(rootPackage + ".");
    }

    private static String simpleName(
            final String qualifiedName) {
        return qualifiedName.substring(qualifiedName.lastIndexOf('.') + 1);
    }

    /**
     * Collects distinct names into an immutable set. This module uses no Guava, and Guava's
     * collectors are the only ones the style allows, so the names go through an array instead.
     */
    private static Set<String> toSet(
            final Stream<String> names) {
        return Set.of(names.distinct().toArray(String[]::new));
    }

}
