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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

/**
 * Builders and entities. Every line marked "Violation" must be reported by the rules it names, and
 * by no others.
 */
@JsonDeserialize(builder = InputStyleEntities.Builder.class)
public interface InputStyleEntities {

    @JsonProperty("path")
    String getPath();

    String getSize(); // Violation: JsonPropertyOnGetters

    default Builder toBuilder() { // Violation: ToBuilderJsonIgnore
        return new Builder();
    }

    @Override
    @JsonIgnore // Violation: JsonIgnoreBeforeOverride
    String toString();

    final class Builder {

        private String path_;

        @JsonProperty("path")
        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

        public Builder setSize(
                final String size) { // Violation above: JsonPropertyOnSetters
            return this;
        }

        @JsonProperty("other")
        public Builder withOther(
                final String other) { // Violation above 2: BuilderSetterName
            return this;
        }

        public static Builder of(
                final String path) { // Violation above: BuilderFactoryName
            return new Builder().setPath(path);
        }

        public static Builder builder() { // Violation: NoStaticBuilderMethod, BuilderFactoryName
            return new Builder();
        }

        public InputStyleEntities build() {
            return InputStyleEntities.EMPTY;
        }

    }

}
