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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

/**
 * Names. Every line marked "Violation" must be reported by the rules it names, and by no others.
 */
public final class InputStyleNaming<Item> { // Violation: ClassTypeParameterName

    private static final Logger LOGGER = LoggerFactory.getLogger(InputStyleNaming.class); // Violation: LoggerName

    private static final String lowerConstant = "foobar"; // Violation: ConstantName

    private final String noUnderscore; // Violation: MemberName

    private final String abbreviationHTTPSURL_; // Violation: AbbreviationAsWordInName

    public InputStyleNaming(
            final String Foobar) { // Violation: ParameterName
        noUnderscore = Foobar;
        abbreviationHTTPSURL_ = Foobar;
    }

    public String Upper() { // Violation: MethodName
        return noUnderscore;
    }

    public <Value> Value generic(
            final Value value) { // Violation above: MethodTypeParameterName, MethodTypeParameterName
        return value;
    }

    public String locals() {
        int Count = 0; // Violation: LocalVariableName
        Count++;

        final Function<String, String> function = Value -> Value; // Violation: LambdaParameterName

        return function.apply(noUnderscore) + Count;
    }

    public int pattern(
            final Object foobar) {
        if (foobar instanceof String Text) { // Violation: PatternVariableName
            return Text.length();
        }

        return 0;
    }

    public String caught() {
        try {
            return abbreviationHTTPSURL_;
        } catch (final Exception exception) { // Violation: CatchParameterName
            return lowerConstant;
        }
    }

    public interface Named<Thing> { // Violation: InterfaceTypeParameterName

        Thing get();

    }

    public static final class lowerType { // Violation: TypeName

    }

    public static final class FoobarImpl { // Violation: NoImplClasses

    }

}
