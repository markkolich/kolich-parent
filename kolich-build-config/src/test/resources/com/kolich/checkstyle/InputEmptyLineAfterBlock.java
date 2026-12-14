package foobar;

public final class InputEmptyLineAfterBlock {

    public void anEmptyLineAfterABlockIsFine() {
        if (foobar()) {
            foobar();
        }

        foobar();
    }

    public void aStatementDirectlyAfterABlockIsNot() {
        if (foobar()) {
            foobar();
        }
        foobar(); // violation above
    }

    public void aCommentDirectlyAfterABlockIsNotEither() {
        for (final String foobar : foobars()) {
            foobar(foobar);
        }
        // A note about what follows. // violation above
        foobar();
    }

    public void anotherClosingBraceIsFine() {
        if (foobar()) {
            if (foobar()) {
                foobar();
            }
        }
    }

    public void caseLabelsAreFine(
            final int foobar) {
        switch (foobar) {
            case 1: {
                foobar();
            }
            case 2: {
                foobar();
            }
            default: {
                foobar();
            }
        }
    }

    public void aChainedCallContinuesTheExpression() {
        final String foobar = future_.toCompletableFuture()
                .exceptionally(t -> {
                    return null;
                })
                .join();
    }

    public String aChainedCallAfterABraceOnItsOwnLineContinuesTheExpression() {
        return new Object() {
            @Override
            public String toString() {
                return "foobar";
            }
        }
                .toString();
    }

    public void onlyABraceOnALineOfItsOwnIsChecked() {
        if (foobar()) {
            foobar();
        } else {
            foobar();
        }
        foobar(); // violation above
    }

    public String aBraceInsideATextBlockIsNotABlocks() {
        return """
                {
                  "foobar": {
                    "barfoo": 1
                  }
                }
                """;
    }

    public String aBraceInsideAStringIsNotABlocks() {
        final String foobar = "}";
        return foobar;
    }

}
