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

import com.fasterxml.jackson.databind.ObjectMapper;
import curacao.annotations.Controller;
import curacao.annotations.Injectable;
import curacao.annotations.Route;
import curacao.annotations.parameters.Path;

import static curacao.annotations.Route.Method.GET;
import static foobar.util.PathUtils.normalizePath;
import static foobar.util.UserUtils.userIsNotOwner;

/**
 * A controller and its routes, from CODESTYLE.md. The whole configuration must report nothing
 * here.
 */
@Controller
public final class InputStyleCleanController extends AbstractFoobarController {

    private final FoobarManager foobarManager_;

    private final ObjectMapper objectMapper_;

    @Injectable
    public InputStyleCleanController(
            final FoobarConfig foobarConfig,
            final FoobarManager foobarManager,
            final AcmeObjectMapper acmeObjectMapper) {
        super(foobarConfig);
        foobarManager_ = foobarManager;
        objectMapper_ = acmeObjectMapper.getObjectMapper();
    }

    @Route(value = "^/api/v1/foobar/(?<username>[a-zA-Z0-9]+)$",
            methods = GET)
    public FoobarResponse getFoobarInHomeDirectory(
            @Path("username") final String username,
            final Session session) {
        return getFoobar(username, FoobarManager.ROOT_PATH, session);
    }

    @Route(value = "^/api/v1/foobar/(?<username>[a-zA-Z0-9]+)/(?<path>[a-zA-Z0-9\\-._~%!$&'()*+,;=:@/]*)$",
            methods = GET)
    public FoobarResponse getFoobar(
            @Path("username") final String username,
            @Path("path") final String path,
            final Session session) {
        final String normalizedPath = normalizePath(username, path);

        final Foobar foobar = foobarManager_.getFoobarAtPath(normalizedPath);
        if (foobar == null) {
            throw new ApiNotFoundException("Found no foobar at path: " + normalizedPath);
        } else if (userIsNotOwner(foobar, session)) {
            throw new ApiForbiddenException("Authenticated user is not the owner of foobar: "
                    + normalizedPath);
        }

        return FoobarResponse.Builder.fromFoobar(objectMapper_, foobar)
                .build();
    }

    @Route("^/foobar$")
    public FreeMarkerContent page(
            final Session session) {
        return new FreeMarkerContent.Builder("templates/foobar.ftl")
                .build();
    }

}
