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

package foobar.exceptions;

import com.google.common.collect.ImmutableList;
import foobar.components.aws.FoobarManager; // Violation: ImportControl
import foobar.controllers.Browse; // Violation: ImportControl
import foobar.entities.Foobar; // Violation: ImportControl
import foobar.mappers.response.FoobarMapper; // Violation: ImportControl
import foobar.util.FoobarUtils; // Violation: ImportControl

import java.util.List;

/**
 * The exceptions layer imports every other layer, and may use none of them. It may still use the
 * JDK, java.util included. Every line marked "Violation" must be reported by the rules it names,
 * and by no others.
 */
public final class InputStyleLayersExceptions {

    private static final List<Class<?>> TYPES = ImmutableList.of(
            FoobarManager.class,
            Browse.class,
            Foobar.class,
            FoobarMapper.class,
            FoobarUtils.class);

    public List<Class<?>> getTypes() {
        return TYPES;
    }

}
