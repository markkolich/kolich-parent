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

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

/**
 * An entity and its builder, from CODESTYLE.md. The whole configuration must report nothing here.
 */
@JsonDeserialize(builder = InputStyleCleanEntity.Builder.class)
public interface InputStyleCleanEntity {

    String FOOBAR_ENABLED_PROP = "enabled";

    @JsonProperty("path")
    String getPath();

    @JsonProperty("size")
    long getSize();

    @JsonIgnore
    default Builder toBuilder() {
        return new Builder()
                .setPath(getPath())
                .setSize(getSize());
    }

    enum Visibility {
        PUBLIC,
        PRIVATE
    }

    final class Builder {

        private String path_;
        private long size_;

        @JsonProperty("path")
        public Builder setPath(
                final String path) {
            path_ = path;
            return this;
        }

        @JsonProperty("size")
        public Builder setSize(
                final long size) {
            size_ = size;
            return this;
        }

        public static Builder fromFoobar(
                final InputStyleCleanEntity foobar) {
            return foobar.toBuilder();
        }

        public InputStyleCleanEntity build() {
            checkNotNull(path_, "Path cannot be null.");
            checkState(size_ >= 0L, "Size must be >= 0.");

            return new InputStyleCleanEntity() {
                @Override
                public String getPath() {
                    return path_;
                }

                @Override
                public long getSize() {
                    return size_;
                }
            };
        }

    }

}
