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

package com.kolich.pmd;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.kolich.ViolationMarks;
import com.kolich.ViolationMarks.Mark;
import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.PmdAnalysis;
import net.sourceforge.pmd.lang.LanguageRegistry;
import net.sourceforge.pmd.lang.rule.Rule;
import net.sourceforge.pmd.lang.rule.RuleSetLoader;
import net.sourceforge.pmd.reporting.Report;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Runs kolich/pmd/ruleset.xml, as a build does, over the inputs beside this package, and checks that
 * it reports what each input marks (see {@link ViolationMarks}): every rule on the lines it names,
 * and nothing else. A rule is named as the ruleset names it, e.g. LiteralsFirstInComparisons.
 *
 * <p>It also runs the ruleset over the InputStyleClean inputs of the Checkstyle tests, the style
 * written the right way, which must report nothing: the two tools must agree on what is right.
 *
 * <p>Checkstyle and PMD need different major versions of Saxon, so these tests run in a Surefire
 * execution of their own, without Checkstyle on the classpath. See pom.xml.
 */
public final class PmdRulesTest {

    private static final String RULESET = "kolich/pmd/ruleset.xml";

    // The Java the applications are written in, as the maven-pmd-plugin's targetJdk gives it.
    private static final String JAVA = "java";
    private static final String JAVA_VERSION = "25";

    private static final String PMD_INPUTS_DIR = "/com/kolich/pmd";
    private static final String PMD_INPUT_PREFIX = "InputPmd";
    private static final String CLEAN_INPUTS_DIR = "/com/kolich/checkstyle/style";
    private static final String CLEAN_INPUT_PREFIX = "InputStyleClean";
    private static final String JAVA_SUFFIX = ".java";

    private static final String CLASS_PATH_PROP = "java.class.path";
    private static final String JAVA_HOME_PROP = "java.home";

    @TestFactory
    public List<DynamicTest> reportsMarkedRulesTest() throws Exception {
        return Stream.concat(inputs(PMD_INPUTS_DIR, PMD_INPUT_PREFIX).stream(),
                        inputs(CLEAN_INPUTS_DIR, CLEAN_INPUT_PREFIX).stream())
                .map(input -> DynamicTest.dynamicTest(input.getFileName().toString(),
                        () -> assertReportsMarkedRules(input)))
                .collect(ImmutableList.toImmutableList());
    }

    @Test
    public void everyRuleIsExercisedTest() throws Exception {
        final ImmutableSet.Builder<String> marked = ImmutableSet.builder();
        for (final Path input : inputs(PMD_INPUTS_DIR, PMD_INPUT_PREFIX)) {
            for (final Mark mark : ViolationMarks.read(input)) {
                marked.add(mark.rule());
            }
        }

        final Set<String> rules = new RuleSetLoader().loadFromResource(RULESET).getRules().stream()
                .map(Rule::getName)
                .collect(ImmutableSet.toImmutableSet());
        assertEquals(ImmutableSet.of(), Sets.difference(rules, marked.build()),
                "Rules in the ruleset that no input exercises");
        assertEquals(ImmutableSet.of(), Sets.difference(marked.build(), rules),
                "Rules marked in an input that the ruleset does not have");
    }

    private static void assertReportsMarkedRules(
            final Path input) throws Exception {
        final PMDConfiguration config = new PMDConfiguration();
        config.setDefaultLanguageVersion(LanguageRegistry.PMD.getLanguageVersionById(JAVA, JAVA_VERSION));
        config.addRuleSet(RULESET);
        config.prependAuxClasspath(auxClasspath());
        config.setIgnoreIncrementalAnalysis(true);
        config.addInputPath(input);

        try (PmdAnalysis analysis = PmdAnalysis.create(config)) {
            final Report report = analysis.performAnalysisAndCollectReport();
            assertEquals(ImmutableList.of(), report.getProcessingErrors(), "PMD failed to process " + input);
            assertEquals(ImmutableList.of(), report.getConfigurationErrors(), "Rules PMD could not configure");
            assertEquals(0, analysis.getReporter().numErrors(), "Errors PMD reported");

            final List<String> reported = report.getViolations().stream()
                    .map(violation -> new Mark(violation.getBeginLine(), violation.getRule().getName()).toString())
                    .sorted()
                    .collect(ImmutableList.toImmutableList());
            final List<String> expected = ViolationMarks.read(input).stream()
                    .map(Mark::toString)
                    .sorted()
                    .collect(ImmutableList.toImmutableList());
            assertEquals(expected, reported, input.getFileName().toString());
        }
    }

    // As the maven-pmd-plugin does, so that types resolve: what the inputs import, and the JDK.
    private static String auxClasspath() {
        final Path jrtFs = Path.of(System.getProperty(JAVA_HOME_PROP), "lib", "jrt-fs.jar");

        return System.getProperty(CLASS_PATH_PROP) + File.pathSeparator + jrtFs;
    }

    private static List<Path> inputs(
            final String dir,
            final String prefix) throws Exception {
        final URL resource = PmdRulesTest.class.getResource(dir);
        assertNotNull(resource, "No inputs at: " + dir);

        try (Stream<Path> files = Files.list(Path.of(resource.toURI()))) {
            final List<Path> inputs = files
                    .filter(file -> file.getFileName().toString().startsWith(prefix))
                    .filter(file -> file.getFileName().toString().endsWith(JAVA_SUFFIX))
                    .sorted()
                    .collect(ImmutableList.toImmutableList());
            assertFalse(inputs.isEmpty(), "No inputs named " + prefix + "... in: " + dir);

            return inputs;
        }
    }

}
