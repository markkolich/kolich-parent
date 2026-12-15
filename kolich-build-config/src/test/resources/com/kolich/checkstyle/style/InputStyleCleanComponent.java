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

import acme.components.config.aws.AwsConfig;
import com.google.common.collect.ImmutableList;
import curacao.annotations.Component;
import curacao.annotations.Injectable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;
import java.util.List;

import static com.google.common.base.Preconditions.checkNotNull;

/**
 * The style in one screen, from CODESTYLE.md. The whole configuration must report nothing here.
 */
@Component
public final class InputStyleCleanComponent implements FoobarManager {

    private static final Logger LOG = LoggerFactory.getLogger(InputStyleCleanComponent.class);

    private static final String FOOBAR_S3_PREFIX = "foobar/";

    private final FoobarClient foobarClient_;
    private final String bucketName_;

    @Injectable
    public InputStyleCleanComponent(
            final AwsConfig awsConfig,
            final AcmeFoobarClient acmeFoobarClient) {
        foobarClient_ = acmeFoobarClient.getFoobarClient();
        bucketName_ = awsConfig.getAwsS3BucketName();
    }

    @Nullable
    @Override
    public Foobar getFoobarForKey(
            final String key) {
        checkNotNull(key, "Key cannot be null.");

        try {
            final FoobarRequest request = FoobarRequest.builder()
                    .bucket(bucketName_)
                    .key(FOOBAR_S3_PREFIX + key)
                    .build();

            return foobarClient_.getFoobar(request);
        } catch (final Exception e) {
            LOG.warn("Failed to get foobar for key: {}", key, e);
            return null;
        }
    }

    @Override
    public List<Foobar> listFoobars(
            final String owner,
            final Foobar.Visibility visibility) {
        checkNotNull(owner, "Owner cannot be null.");
        checkNotNull(visibility, "Visibility cannot be null.");

        final List<Foobar> foobars = foobarClient_.listFoobars(bucketName_, owner);
        if (foobars == null) {
            return ImmutableList.of();
        }

        return foobars.stream()
                .filter(f -> visibility.equals(f.getVisibility()))
                .collect(ImmutableList.toImmutableList());
    }

}
