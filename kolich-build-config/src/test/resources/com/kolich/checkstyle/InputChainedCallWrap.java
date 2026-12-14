package foobar;

public final class InputChainedCallWrap {

    public void aChainOnOneLineIsFine() {
        final String foobar = foobar_.trim().strip().toLowerCase();
    }

    public void aBrokenChainWithOneCallPerLineIsFine() {
        final List<String> foobars = foobarList_.stream()
                .filter(f -> f.isBlank())
                .map(String::trim)
                .toList();
    }

    public void aChainMayOpenWithSeveralCallsOnItsFirstLine() {
        final List<String> foobars = foobarHolder_.getFoobars().stream()
                .map(String::trim)
                .toList();
    }

    public void laterCallsSharingALine() {
        final List<String> foobars = foobarList_.stream()
                .filter(f -> f.isBlank()).map(String::trim) // violation
                .toList();
    }

    public void theFirstBreakMayComeBeforeTheFirstCall() {
        final String foobar = foobar_
                .trim().strip(); // violation
    }

    public void aCallAfterALambdaBlock() {
        final String foobar = future_.toCompletableFuture()
                .exceptionally(t -> {
                    return null;
                }).join(); // violation
    }

    public void aBuilderWithOneCallPerLineIsFine() {
        final Foobar foobar = new Foobar.Builder()
                .setFoobar("foobar")
                .build();
    }

    public void aBuilderWithCallsSharingALine() {
        final Foobar foobar = new Foobar.Builder()
                .setFoobar("foobar").setBarfoo("barfoo") // violation
                .build();
    }

    public void aChainStartingFromAStaticImportIsFine() {
        final JobDetail job = newJob(FoobarJob.class)
                .withIdentity("foobar")
                .build();
    }

    public void wrappingInsideTheArgumentsIsNotABreak() {
        Mockito.when(foobarManager_.getFoobar(ArgumentMatchers.eq("foobar"),
                ArgumentMatchers.any())).thenReturn(foobar_);
    }

    public void aChainInsideAnArgumentIsAChainOfItsOwn() {
        LOG.info("Foobars: {}", foobarList_.stream()
                .map(String::trim).toList()); // violation
    }

}
