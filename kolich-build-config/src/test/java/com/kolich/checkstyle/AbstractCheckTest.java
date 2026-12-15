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
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;
import com.puppycrawl.tools.checkstyle.TreeWalker;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.AuditListener;
import com.puppycrawl.tools.checkstyle.api.Configuration;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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
 *
 * <p>A rule that config.xml writes as an XPath query or a regular expression, rather than as a
 * check class of its own, is tested the same way: {@link #configFromConfigXml} takes it from
 * config.xml by its id.
 */
public abstract class AbstractCheckTest {

    private static final Pattern VIOLATION_MARKER = Pattern.compile("// violation(?: (above|below))?$");

    private static final String ABOVE = "above";
    private static final String BELOW = "below";

    private static final String UTF_8 = StandardCharsets.UTF_8.name();

    private static final String CONFIG_XML_PATH = "/kolich/checkstyle/config.xml";
    private static final String ID_PROP = "id";

    // Set by the maven-checkstyle-plugin in a build; a rule taken out of config.xml never reads them.
    private static final String SUPPRESSIONS_FILE_PROP = "checkstyle.suppressions.file";
    private static final String HEADER_FILE_PROP = "checkstyle.header.file";

    /**
     * A configuration for the given check with no properties set, so that it runs on its
     * defaults.
     */
    protected final DefaultConfiguration configFor(
            final Class<?> check) {
        return new DefaultConfiguration(check.getName());
    }

    /**
     * The module in config.xml that carries the given id, exactly as the build configures it, so
     * that a rule written there as an XPath query or a regular expression is tested as written.
     */
    protected final Configuration configFromConfigXml(
            final String id) throws Exception {
        final Properties properties = new Properties();
        properties.setProperty(SUPPRESSIONS_FILE_PROP, SUPPRESSIONS_FILE_PROP);
        properties.setProperty(HEADER_FILE_PROP, HEADER_FILE_PROP);

        final Configuration checker = loadConfigXml(properties);
        final List<Configuration> modules = Arrays.stream(checker.getChildren())
                .flatMap(c -> Stream.concat(Stream.of(c), Arrays.stream(c.getChildren())))
                .collect(ImmutableList.toImmutableList());
        final ImmutableList.Builder<Configuration> matches = ImmutableList.builder();
        for (final Configuration module : modules) {
            if (hasId(module, id)) {
                matches.add(module);
            }
        }

        final List<Configuration> found = matches.build();
        assertEquals(1, found.size(), "Modules in config.xml with id: " + id);

        return found.get(0);
    }

    /**
     * Asserts that the configured check reports exactly the lines the input marks, and that every
     * message it reports was found in messages.properties, or in config.xml for a rule taken from
     * there.
     */
    protected final void assertReportsMarkedLines(
            final Configuration checkConfig,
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

    /**
     * The whole of config.xml, the Checker at its root, with its properties expanded from the
     * given ones.
     */
    protected static Configuration loadConfigXml(
            final Properties properties) throws Exception {
        final URL configXml = AbstractCheckTest.class.getResource(CONFIG_XML_PATH);
        assertNotNull(configXml, "No configuration at: " + CONFIG_XML_PATH);

        return ConfigurationLoader.loadConfiguration(configXml.toString(), new PropertiesExpander(properties));
    }

    protected static Path inputPath(
            final String input) throws Exception {
        final URL resource = AbstractCheckTest.class.getResource(input);
        assertNotNull(resource, "No input named: " + input);

        return Path.of(resource.toURI());
    }

    /**
     * Every violation that the given configuration, a Checker at its root, reports for the input.
     * Fails if a check throws instead.
     */
    protected static List<AuditEvent> audit(
            final Configuration root,
            final Path input) throws Exception {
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

    private static boolean hasId(
            final Configuration module,
            final String id) throws Exception {
        return ImmutableList.copyOf(module.getPropertyNames()).contains(ID_PROP)
                && id.equals(module.getProperty(ID_PROP));
    }

    private static List<AuditEvent> runCheck(
            final Configuration checkConfig,
            final Path input) throws Exception {
        final DefaultConfiguration treeWalker = new DefaultConfiguration(TreeWalker.class.getName());
        treeWalker.addChild(checkConfig);
        final DefaultConfiguration root = new DefaultConfiguration(Checker.class.getSimpleName());
        root.addChild(treeWalker);

        return audit(root, input);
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
