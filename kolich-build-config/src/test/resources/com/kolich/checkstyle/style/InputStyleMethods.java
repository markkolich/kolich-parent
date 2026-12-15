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

package foobar;

import com.google.common.base.Preconditions;
import foobar.util.PathUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

/**
 * Preconditions, logging, parameter wrapping and annotations. Every line marked "Violation" must
 * be reported by the rules it names, and by no others.
 */
public final class InputStyleMethods implements Foobar {

    private static final Logger LOG = LoggerFactory.getLogger(InputStyleMethods.class);

    private final String path_;

    public InputStyleMethods(
            final String path) {
        path_ = path;
    }

    public String qualifiedPrecondition(
            final String path) {
        Preconditions.checkNotNull(path, "Path cannot be null."); // Violation: StaticImportPreconditions

        return path;
    }

    public String noMessage(
            final String path) {
        checkNotNull(path); // Violation: PreconditionMessage

        return path;
    }

    public String messageEnding(
            final String path) {
        checkNotNull(path, "Path cannot be null"); // Violation: PreconditionMessageEnding

        return path;
    }

    public String noEmptyLine(
            final String path) {
        checkNotNull(path, "Path cannot be null.");
        return path; // Violation: PreconditionParagraph
    }

    public void logging(
            final String path) {
        LOG.warn("Failed to get foobar: " + path); // Violation: NoLogConcatenation
        LOG.warn("failed to get foobar: {}", path); // Violation: LogMessageStartsWithCapital
    }

    public String helper(
            final String path) {
        return PathUtils.normalizePath(path); // Violation: StaticImportHelpers
    }

    public String firstParameter(final String path) { // Violation: ParametersStartOnANewLine
        return path;
    }

    public String parametersPerLine(
            final String first, final String second) { // Violation: OneParameterPerLine
        return first + second;
    }

    public String closeParenthesis(
            final String path
    ) { // Violation: NoLeadingCloseParenthesis
        return path;
    }

    @Nullable public String sameLine() { // Violation: AnnotationOnItsOwnLine
        return null;
    }

    @Override
    @Nullable // Violation above: NullabilityAnnotationBeforeOverride
    public String getPath() {
        return null;
    }

    public void stateWithoutEmptyLine() {
        checkState(path_ != null, "Path cannot be null.");
        LOG.debug("Path: {}", path_); // Violation: PreconditionParagraph
    }

}
