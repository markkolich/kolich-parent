package foobar.controllers;

import foobar.entities.Resource;
import foobar.util.PathUtils;
import foobar.util.UserUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.function.Function;

import static foobar.util.FileUtils.humanReadableByteCountBin;

public final class InputStaticImportHelpers {

    public String anOwnHelperCalledThroughItsClass(
            final String path) {
        return PathUtils.normalizePath("foobar", path); // violation
    }

    public boolean aClassEndingInUtilToo(
            final Resource resource) {
        return UserUtil.userIsOwner(resource, "foobar"); // violation
    }

    public String aStaticImportIsFine(
            final long size) {
        return humanReadableByteCountBin(size);
    }

    public boolean aHelperFromAnotherLibraryStaysQualified(
            final String foobar) {
        return StringUtils.isBlank(foobar);
    }

    public Resource anOwnClassThatIsNotAHelperStaysQualified() {
        return Resource.Builder.fromFoobar("foobar");
    }

    public String aHelperInTheSamePackageNeedsNoImport(
            final String foobar) {
        return ControllerUtils.escape(foobar); // violation
    }

    public Function<String, String> aMethodReferenceIsLeftAlone() {
        return PathUtils::normalize;
    }

    public String aConstantIsLeftAlone() {
        return PathUtils.SLASH_STRING;
    }

}
