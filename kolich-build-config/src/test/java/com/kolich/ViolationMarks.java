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

package com.kolich;

import com.google.common.collect.ImmutableList;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the violations an input expects from the comments that mark them, for the tests that run
 * the whole of a ruleset, Checkstyle's or PMD's, over inputs in src/test/resources.
 *
 * <p>An input marks the rules it expects with a trailing comment that names them:
 * {@code // Violation: FinalParameters, FinalLocalVariable} for the line it is on, or
 * {@code // Violation above: ...} and {@code // Violation below: ...} for the line before or after
 * it. A number, as in {@code // Violation above 2: ...}, counts further, for a rule reported on a
 * line that cannot carry a comment of its own: an empty line, a Javadoc line, or a line whose
 * rule a trailing comment would hide. A rule named twice is expected twice. An input with no marks
 * expects nothing.
 */
public final class ViolationMarks {

    private static final Pattern VIOLATION_MARKER =
            Pattern.compile("// Violation(?: (above|below)(?: (\\d+))?)?: ([\\w, ]+)$");

    private static final String ABOVE = "above";
    private static final String BELOW = "below";
    private static final String RULE_SEPARATOR = ",";

    // Cannot instantiate
    private ViolationMarks() {
    }

    /**
     * Every violation the input marks, in the order it marks them.
     */
    public static List<Mark> read(
            final Path input) throws Exception {
        final List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
        final ImmutableList.Builder<Mark> marks = ImmutableList.builder();
        for (int index = 0; index < lines.size(); index++) {
            final Matcher matcher = VIOLATION_MARKER.matcher(lines.get(index));
            if (!matcher.find()) {
                continue;
            }

            final int distance = matcher.group(2) == null ? 1 : Integer.parseInt(matcher.group(2));
            final int line;
            if (ABOVE.equals(matcher.group(1))) {
                line = index + 1 - distance;
            } else if (BELOW.equals(matcher.group(1))) {
                line = index + 1 + distance;
            } else {
                line = index + 1;
            }

            for (final String rule : matcher.group(3).split(RULE_SEPARATOR)) {
                marks.add(new Mark(line, rule.strip()));
            }
        }

        return marks.build();
    }

    /**
     * A rule the input expects to be reported on the given line, written as "line: rule" so that
     * a failed comparison reads as a list of them.
     */
    public record Mark(int line, String rule) {

        @Override
        public String toString() {
            return line + ": " + rule;
        }

    }

}
