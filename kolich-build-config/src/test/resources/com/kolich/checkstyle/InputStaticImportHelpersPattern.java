package foobar.controllers;

import foobar.util.PathHelper;
import foobar.util.PathUtils;

public final class InputStaticImportHelpersPattern {

    public String aClassMatchingTheConfiguredPattern(
            final String path) {
        return PathHelper.normalizePath("foobar", path); // violation
    }

    public String aClassOutsideItIsNoLongerAHelper(
            final String path) {
        return PathUtils.normalizePath("foobar", path);
    }

}
