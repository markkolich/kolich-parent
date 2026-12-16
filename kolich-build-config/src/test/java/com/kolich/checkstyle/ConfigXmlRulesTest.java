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

import org.junit.jupiter.api.Test;

/**
 * The rules that config.xml writes as XPath queries, regular expressions or configured standard
 * checks, each run as the build configures it over an input that marks what it must report.
 */
public final class ConfigXmlRulesTest extends AbstractCheckTest {

    @Test
    public void builderSetterNameTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("BuilderSetterName"), "InputBuilderSetterName.java");
    }

    @Test
    public void builderFactoryNameTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("BuilderFactoryName"), "InputBuilderFactoryName.java");
    }

    @Test
    public void noStaticBuilderMethodTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("NoStaticBuilderMethod"), "InputNoStaticBuilderMethod.java");
    }

    @Test
    public void jsonPropertyOnGettersTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("JsonPropertyOnGetters"), "InputJsonPropertyOnGetters.java");
    }

    @Test
    public void jsonPropertyOnSettersTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("JsonPropertyOnSetters"), "InputJsonPropertyOnSetters.java");
    }

    @Test
    public void toBuilderJsonIgnoreTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("ToBuilderJsonIgnore"), "InputToBuilderJsonIgnore.java");
    }

    @Test
    public void apiRouteMethodsTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("ApiRouteMethods"), "InputApiRouteMethods.java");
    }

    @Test
    public void sessionParameterLastTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("SessionParameterLast"), "InputSessionParameterLast.java");
    }

    @Test
    public void testMethodPublicTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("TestMethodPublic"), "InputTestMethodPublic.java");
    }

    @Test
    public void staticImportAssertionsTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("StaticImportAssertions"), "InputStaticImportAssertions.java");
    }

    @Test
    public void testFrameworksTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("TestFrameworks"), "InputTestFrameworks.java");
    }

    @Test
    public void noTodoCommentTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("NoTodoComment"), "InputNoTodoComment.java");
    }

    @Test
    public void noStaticStarImportTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("NoStaticStarImport"), "InputNoStaticStarImport.java");
    }

    @Test
    public void staticImportPreconditionsTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("StaticImportPreconditions"),
                "InputStaticImportPreconditions.java");
    }

    @Test
    public void noLogConcatenationTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("NoLogConcatenation"), "InputNoLogConcatenation.java");
    }

    @Test
    public void guavaImmutableCollectorsTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("GuavaImmutableCollectors"), "InputGuavaImmutableCollectors.java");
    }

    @Test
    public void constantOnTheLeftOfEqualsTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("ConstantOnTheLeftOfEquals"),
                "InputConstantOnTheLeftOfEquals.java");
    }

    @Test
    public void noThisQualifierTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("NoThisQualifier"), "InputNoThisQualifier.java");
    }

    @Test
    public void jsonIgnoreBeforeOverrideTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("JsonIgnoreBeforeOverride"), "InputJsonIgnoreBeforeOverride.java");
    }

    @Test
    public void preconditionMessageEndingTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("PreconditionMessageEnding"),
                "InputPreconditionMessageEnding.java");
    }

    @Test
    public void mockitoByClassNameTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("MockitoByClassName"), "InputMockitoByClassName.java");
    }

    @Test
    public void chainedCallArgumentTest() throws Exception {
        assertReportsMarkedLines(configFromConfigXml("ChainedCallArgument"), "InputChainedCallArgument.java");
    }

}
