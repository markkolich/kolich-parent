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

import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import org.junit.jupiter.api.Test;

public final class StaticImportHelpersCheckTest extends AbstractCheckTest {

    @Test
    public void reportsTheMarkedLinesTest() throws Exception {
        assertReportsMarkedLines(configFor(StaticImportHelpersCheck.class), "InputStaticImportHelpers.java");
    }

    @Test
    public void wildcardImportFromOutsideStopsTheSamePackageInferenceTest() throws Exception {
        assertReportsMarkedLines(configFor(StaticImportHelpersCheck.class),
                "InputStaticImportHelpersOutsideWildcard.java");
    }

    @Test
    public void wildcardImportFromTheApplicationKeepsTheSamePackageInferenceTest() throws Exception {
        assertReportsMarkedLines(configFor(StaticImportHelpersCheck.class),
                "InputStaticImportHelpersOwnWildcard.java");
    }

    @Test
    public void helperClassCallingItselfIsLeftAloneTest() throws Exception {
        assertReportsMarkedLines(configFor(StaticImportHelpersCheck.class), "InputStaticImportHelpersSelf.java");
    }

    @Test
    public void fileInTheDefaultPackageIsLeftAloneTest() throws Exception {
        assertReportsMarkedLines(configFor(StaticImportHelpersCheck.class),
                "InputStaticImportHelpersDefaultPackage.java");
    }

    @Test
    public void classNamePatternIsConfigurableTest() throws Exception {
        final DefaultConfiguration config = configFor(StaticImportHelpersCheck.class);
        config.addProperty("classNamePattern", "^.+Helper$");

        assertReportsMarkedLines(config, "InputStaticImportHelpersPattern.java");
    }

}
