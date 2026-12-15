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
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.kolich.ViolationMarks;
import com.kolich.ViolationMarks.Mark;
import com.puppycrawl.tools.checkstyle.api.AuditEvent;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the whole of config.xml, exactly as a build does, over the inputs in the style folder beside
 * this package, and checks that it reports what each input marks (see {@link ViolationMarks}):
 * every rule on the lines it names, and nothing else.
 *
 * <p>A rule is named by its id in config.xml, or by its check's name without the "Check" suffix
 * when it has none. An input with no marks must report nothing: the InputStyleClean inputs are the
 * style written the right way.
 *
 * <p>Unlike the tests of single rules, these run every rule together, so they also catch two
 * rules that report the same thing, and a rule that fires on code that another rule asks for.
 */
public final class StyleRulesTest extends AbstractCheckTest {

    private static final Pattern MESSAGE_KEY = Pattern.compile("[\\w.]+");

    private static final String STYLE_DIR = "style";
    // Skipped by suppressions.xml, as protoc's output is in a build.
    private static final String GENERATED_INPUT = "style/generated-sources/InputStyleGenerated.java";
    private static final String JAVA_SUFFIX = ".java";
    private static final String CHECK_SUFFIX = "Check";

    private static final String ID_PROP = "id";

    private static final String SUPPRESSIONS_FILE_PROP = "checkstyle.suppressions.file";
    private static final String HEADER_FILE_PROP = "checkstyle.header.file";
    private static final String SUPPRESSIONS_PATH = "/kolich/checkstyle/suppressions.xml";
    private static final String HEADER_PATH = "/kolich/checkstyle/LICENSE.txt";

    // Modules that report nothing of their own, so no input can mark them.
    private static final Set<String> SILENT_MODULES = ImmutableSet.of("TreeWalker", "SuppressionFilter");

    @TestFactory
    public List<DynamicTest> reportsMarkedRulesTest() throws Exception {
        final Configuration root = loadConfigXml(buildProperties());

        return styleInputs().stream()
                .map(input -> DynamicTest.dynamicTest(input.getFileName().toString(),
                        () -> assertReportsMarkedRules(root, input)))
                .collect(ImmutableList.toImmutableList());
    }

    @Test
    public void everyRuleIsExercisedTest() throws Exception {
        final ImmutableSet.Builder<String> marked = ImmutableSet.builder();
        for (final Path input : styleInputs()) {
            for (final Mark mark : ViolationMarks.read(input)) {
                marked.add(mark.rule());
            }
        }

        final Set<String> rules = ruleLabels(loadConfigXml(buildProperties()));
        assertEquals(ImmutableSet.of(), Sets.difference(rules, marked.build()),
                "Rules in config.xml that no style input exercises");
        assertEquals(ImmutableSet.of(), Sets.difference(marked.build(), rules),
                "Rules marked in a style input that config.xml does not have");
    }

    @Test
    public void generatedSourcesAreSkippedTest(
            @TempDir final Path temp) throws Exception {
        final Configuration root = loadConfigXml(buildProperties());
        final Path generated = inputPath(GENERATED_INPUT);
        assertTrue(audit(root, generated).isEmpty(), "Reported a file under generated-sources");

        // The same file anywhere else is reported, so the check above passes for the right reason.
        final Path copy = Files.copy(generated, temp.resolve(generated.getFileName()));
        assertFalse(audit(root, copy).isEmpty(), "Reported nothing for the file outside generated-sources");
    }

    @Test
    public void cleanInputsExistTest() throws Exception {
        final ImmutableList.Builder<Path> clean = ImmutableList.builder();
        for (final Path input : styleInputs()) {
            if (ViolationMarks.read(input).isEmpty()) {
                clean.add(input);
            }
        }

        assertFalse(clean.build().isEmpty(), "No style input is written the right way");
    }

    private static void assertReportsMarkedRules(
            final Configuration root,
            final Path input) throws Exception {
        final List<AuditEvent> events = audit(root, input);

        final List<String> reported = events.stream()
                .map(event -> new Mark(event.getLine(), label(event)).toString())
                .sorted()
                .collect(ImmutableList.toImmutableList());
        final List<String> expected = ViolationMarks.read(input).stream()
                .map(Mark::toString)
                .sorted()
                .collect(ImmutableList.toImmutableList());
        assertEquals(expected, reported, input.getFileName().toString());

        for (final AuditEvent event : events) {
            // A message that is missing from messages.properties comes back as its own key. A rule
            // with a message of its own in config.xml uses that message as its key, so the test is
            // for the shape of a key, not for the two being equal.
            assertFalse(MESSAGE_KEY.matcher(event.getMessage()).matches(), event.getMessage());
        }
    }

    // The real header and suppressions, as the maven-checkstyle-plugin passes them in a build.
    private static Properties buildProperties() {
        final Properties properties = new Properties();
        properties.setProperty(SUPPRESSIONS_FILE_PROP, resource(SUPPRESSIONS_PATH));
        properties.setProperty(HEADER_FILE_PROP, resource(HEADER_PATH));

        return properties;
    }

    private static String resource(
            final String path) {
        final URL url = StyleRulesTest.class.getResource(path);
        assertNotNull(url, "No resource at: " + path);

        return url.toString();
    }

    private static List<Path> styleInputs() throws Exception {
        try (Stream<Path> files = Files.list(inputPath(STYLE_DIR))) {
            final List<Path> inputs = files
                    .filter(file -> file.getFileName().toString().endsWith(JAVA_SUFFIX))
                    .sorted()
                    .collect(ImmutableList.toImmutableList());
            assertFalse(inputs.isEmpty(), "No style inputs in: " + STYLE_DIR);

            return inputs;
        }
    }

    // Every module in config.xml that reports violations, by the label its violations carry.
    private static Set<String> ruleLabels(
            final Configuration root) throws Exception {
        final ImmutableSet.Builder<String> labels = ImmutableSet.builder();
        for (final Configuration module : root.getChildren()) {
            addRuleLabels(module, labels);
        }

        return labels.build();
    }

    private static void addRuleLabels(
            final Configuration module,
            final ImmutableSet.Builder<String> labels) throws Exception {
        if (!SILENT_MODULES.contains(module.getName())) {
            final boolean hasId = ImmutableList.copyOf(module.getPropertyNames()).contains(ID_PROP);
            labels.add(hasId ? module.getProperty(ID_PROP) : checkName(module.getName()));
        }

        for (final Configuration child : module.getChildren()) {
            addRuleLabels(child, labels);
        }
    }

    private static String label(
            final AuditEvent event) {
        return event.getModuleId() == null ? checkName(event.getSourceName()) : event.getModuleId();
    }

    // A check by its simple name without the suffix, as config.xml names it: FinalParametersCheck
    // and com.puppycrawl.tools.checkstyle.checks.FinalParametersCheck are both FinalParameters.
    private static String checkName(
            final String name) {
        final String simpleName = name.substring(name.lastIndexOf('.') + 1);

        return simpleName.endsWith(CHECK_SUFFIX)
                ? simpleName.substring(0, simpleName.length() - CHECK_SUFFIX.length())
                : simpleName;
    }

}
