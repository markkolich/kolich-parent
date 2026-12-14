package foobar.controllers;

import foobar.util.PathUtils;
import org.apache.commons.lang3.*;

public final class InputStaticImportHelpersOutsideWildcard {

    public boolean anUnimportedHelperMayComeFromTheWildcard(
            final String foobar) {
        return StringUtils.isBlank(foobar);
    }

    public String anImportedOwnHelperIsStillChecked(
            final String path) {
        return PathUtils.normalizePath("foobar", path); // violation
    }

}
