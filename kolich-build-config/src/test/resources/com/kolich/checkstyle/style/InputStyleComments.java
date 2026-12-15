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

/**
 * Comments and Javadoc. Every line marked "Violation" must be reported by the rules it names, and
 * by no others.
 */
public final class InputStyleComments {

    private final String path_;

    public InputStyleComments(
            final String path) {
        path_ = path;
    }

    public String lineComments() {
        //No space after the slashes.
        // Violation above: SpaceAfterCommentSlashes

        // lower case.
        // Violation above: CommentCapital

        // TODO: finish this.
        // Violation above: NoTodoComment

        return path_;
    }

    /** One line. */
    public String oneLine() { // Violation above: NoSingleLineJavadoc
        return path_;
    }

    /** One line with {@code path}. */
    public String oneLineWithATag() { // Violation above: NoSingleLineJavadoc, SingleLineJavadoc
        return path_;
    }

    /**
     * Returns the path.
     *
     * @return the path.
     */
    public String returnTag() { // Violation above 2: NoParamOrReturnTags
        return path_;
    }

    /**
     * Joins the path.
     *
     * @param missing a parameter that does not exist.
     */
    public String paramTag() { // Violation above 2: NoParamOrReturnTags, JavadocMethod
        return path_;
    }

    /**
     * Throws.
     *
     * @throws Exception
     */
    public String emptyDescription() throws Exception { // Violation above 2: NonEmptyAtclauseDescription
        return path_;
    }

    /**
     * Throws.
     *
     * @throws Exception when the path
     * is missing.
     */
    public String continuation() throws Exception { // Violation above 2: JavadocTagContinuationIndentation
        return path_;
    }

    /**
     * Deprecated.
     *
     * @deprecated use something else.
     * @throws Exception when the path is missing.
     */
    public String tagOrder() throws Exception { // Violation above 2: AtclauseOrder
        return path_;
    }

    /**
     * This method returns the path.
     */
    public String summary() { // Violation above 3: SummaryJavadoc
        return path_;
    }

    /**
     * Missing its asterisk
       on this line.
     */
    public String leadingAsterisk() { // Violation above 2: JavadocMissingLeadingAsterisk
        return path_;
    }

    /**
     *Missing the space after the asterisk.
     */
    public String whitespaceAfterAsterisk() { // Violation above 2: JavadocMissingWhitespaceAfterAsterisk
        return path_;
    }

    /** Starts on the first line.
     */
    public String contentLocation() { // Violation above 2: JavadocContentLocation
        return path_;
    }

    public String misplaced() {
        /**
         * A Javadoc comment inside a method.
         */
        return path_; // Violation above 3: InvalidJavadocPosition
    }

}
