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

import com.google.common.collect.ImmutableList;
import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Runs a check over an input file and compares what it reports with what the input expects.
 *
 * <p>An input marks each expected violation with a trailing comment: {@code // violation} for the
 * line it is on, or {@code // violation above} and {@code // violation below} for the line before
 * or after it. The last two are for a violation reported on an empty line, which cannot carry a
 * comment of its own. The inputs live in src/test/resources, beside this package, so that they
 * are parsed by the check but never compiled.
 */
public abstract class AbstractCheckTest {

    private static final Pattern VIOLATION_MARKER = Pattern.compile("// violation(?: (above|below))?$");

    private static final String ABOVE = "above";
    private static final String BELOW = "below";

    private static final String UTF_8 = StandardCharsets.UTF_8.name();

    /**
     * A configuration for the given check with no properties set, so that it runs on its
     * defaults.
     */
    protected final DefaultConfiguration configFor(
            final Class<?> check) {
        return new DefaultConfiguration(check.getName());
    }

    /**
     * Asserts that the configured check reports exactly the lines the input marks, and that every
     * message it reports was found in messages.properties.
     */
    protected final void assertReportsMarkedLines(
            final DefaultConfiguration checkConfig,
            final String input) throws Exception {
        final Path path = inputPath(input);
        final List<AuditEvent> events = runCheck(checkConfig, path);

        final List<Integer> reported = events.stream()
                .map(AuditEvent::getLine)
                .sorted()
                .collect(ImmutableList.toImmutableList());
        assertEquals(markedLines(path), reported, input);

        for (final AuditEvent event : events) {
            // A message that is missing from messages.properties comes back as its own key.
            assertNotEquals(event.getViolation().getKey(), event.getMessage());
        }
    }

    private static Path inputPath(
            final String input) throws Exception {
        final URL resource = AbstractCheckTest.class.getResource(input);
        assertNotNull(resource, "No input named: " + input);

        return Path.of(resource.toURI());
    }

    private static List<AuditEvent> runCheck(
            final DefaultConfiguration checkConfig,
            final Path input) throws Exception {
        final DefaultConfiguration treeWalker = new DefaultConfiguration(TreeWalker.class.getName());
        treeWalker.addChild(checkConfig);
        final DefaultConfiguration root = new DefaultConfiguration(Checker.class.getSimpleName());
        root.addChild(treeWalker);

        final Checker checker = new Checker();
        checker.setModuleClassLoader(AbstractCheckTest.class.getClassLoader());
        checker.setCharset(UTF_8);
        checker.configure(root);

        final ImmutableList.Builder<AuditEvent> events = ImmutableList.builder();
        final ImmutableList.Builder<Throwable> failures = ImmutableList.builder();
        checker.addListener(new AuditListener() {
            @Override
            public void auditStarted(
                    final AuditEvent event) {
            }

            @Override
            public void auditFinished(
                    final AuditEvent event) {
            }

            @Override
            public void fileStarted(
                    final AuditEvent event) {
            }

            @Override
            public void fileFinished(
                    final AuditEvent event) {
            }

            @Override
            public void addError(
                    final AuditEvent event) {
                events.add(event);
            }

            @Override
            public void addException(
                    final AuditEvent event,
                    final Throwable throwable) {
                failures.add(throwable);
            }
        });

        try {
            checker.process(ImmutableList.of(input.toFile()));
        } finally {
            checker.destroy();
        }

        assertEquals(ImmutableList.of(), failures.build(), "The check threw while auditing " + input);

        return events.build();
    }

    private static List<Integer> markedLines(
            final Path input) throws Exception {
        final List<String> lines = Files.readAllLines(input, StandardCharsets.UTF_8);
        final ImmutableList.Builder<Integer> marked = ImmutableList.builder();
        for (int index = 0; index < lines.size(); index++) {
            final Matcher matcher = VIOLATION_MARKER.matcher(lines.get(index));
            if (!matcher.find()) {
                continue;
            }

            final int line = index + 1;
            if (ABOVE.equals(matcher.group(1))) {
                marked.add(line - 1);
            } else if (BELOW.equals(matcher.group(1))) {
                marked.add(line + 1);
            } else {
                marked.add(line);
            }
        }

        return ImmutableList.sortedCopyOf(marked.build());
    }

}
