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

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.apache.commons.lang3.StringUtils;

import java.util.concurrent.ThreadFactory;

/**
 * A utility class, from CODESTYLE.md. The whole configuration must report nothing here.
 */
public final class InputStyleCleanUtils {

    private static final ThreadFactory THREAD_FACTORY = new ThreadFactoryBuilder()
            .setDaemon(true)
            .setNameFormat("acme-async-foobar-pool-worker-%d")
            .build();

    private static final long BYTES_PER_GB = 1_073_741_824L;

    // Cannot instantiate
    private InputStyleCleanUtils() {
    }

    public static String normalizeFoobar(
            final String foobar) {
        if (StringUtils.isBlank(foobar)) {
            return "";
        } else if (foobar.length() > 1) {
            return foobar.substring(1);
        }

        return foobar;
    }

    public static ThreadFactory getThreadFactory() {
        return THREAD_FACTORY;
    }

    public static long toGigabytes(
            final long bytes) {
        return bytes / BYTES_PER_GB;
    }

}
