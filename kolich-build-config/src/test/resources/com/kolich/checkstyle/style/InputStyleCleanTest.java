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

import com.google.common.collect.ImmutableSet;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * A test in the style of CODESTYLE.md. The whole configuration must report nothing here.
 */
public final class InputStyleCleanTest extends AbstractFoobarTest {

    @Test
    public void browseUserHomeDirectoryTest() throws Exception {
        final FoobarManager foobarManager = Mockito.mock(FoobarManager.class);
        Mockito.when(foobarManager.getFoobarAtPath(ArgumentMatchers.eq("/foobar")))
                .thenReturn(resourceJsonToObject("mock/browse/foobar.json", Foobar.class));

        final Browse controller = new Browse(foobarConfig_, foobarManager);

        final FoobarResponse response = controller.browse("foobar", generateNewSession("foobar"));
        assertNotNull(response);

        assertEquals(ImmutableSet.of(Foobar.Visibility.PUBLIC), response.getVisibilities());
        Mockito.verify(foobarManager).getFoobarAtPath("/foobar");
    }

    @Test
    public void browseUnauthenticatedTest() throws Exception {
        final Browse controller = new Browse(foobarConfig_, Mockito.mock(FoobarManager.class));

        assertThrows(ApiNotFoundException.class, () -> controller.browse("foobar", null));
    }

}
