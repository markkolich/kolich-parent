package foobar.controllers;

import foobar.util.*;

public final class InputStaticImportHelpersOwnWildcard {

    public String aWildcardImportFromTheApplicationKeepsTheInference(
            final String foobar) {
        return ControllerUtils.escape(foobar); // violation
    }

}
