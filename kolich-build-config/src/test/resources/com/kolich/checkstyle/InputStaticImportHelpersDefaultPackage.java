public final class InputStaticImportHelpersDefaultPackage {

    public String aFileWithoutAPackageIsLeftAlone(
            final String path) {
        return PathUtils.normalizePath("foobar", path);
    }

}
